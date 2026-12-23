package org.example.projet_lutins_service_logistique.service;

import org.example.projet_lutins_service_logistique.entite.Colis;
import org.example.projet_lutins_service_logistique.entite.LigneColis;
import org.example.projet_lutins_service_logistique.entite.ReservationEnAvance;
import org.example.projet_lutins_service_logistique.entite.StatutColis;
import org.example.projet_lutins_service_logistique.messaging.ColisPret;
import org.example.projet_lutins_service_logistique.messaging.ColisRef;
import org.example.projet_lutins_service_logistique.messaging.CommandeEnregistree;
import org.example.projet_lutins_service_logistique.messaging.CommandeReservee;
import org.example.projet_lutins_service_logistique.messaging.EvenementPublisher;
import org.example.projet_lutins_service_logistique.messaging.LigneMessage;
import org.example.projet_lutins_service_logistique.messaging.TourneeDemarree;
import org.example.projet_lutins_service_logistique.repository.ColisRepository;
import org.example.projet_lutins_service_logistique.repository.ReservationEnAvanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Logique metier du service Logistique : constitution des colis. */
@Service
public class ColisService {

    private static final Logger log = LoggerFactory.getLogger(ColisService.class);

    private final ColisRepository colisRepository;
    private final ReservationEnAvanceRepository reservationEnAvanceRepository;
    private final EvenementPublisher publisher;

    public ColisService(ColisRepository colisRepository,
                        ReservationEnAvanceRepository reservationEnAvanceRepository,
                        EvenementPublisher publisher) {
        this.colisRepository = colisRepository;
        this.reservationEnAvanceRepository = reservationEnAvanceRepository;
        this.publisher = publisher;
    }

    // ------------------------------------------------------------------ messages recus

    /** Une commande est enregistree : on cree le colis (en attente de ses cadeaux). */
    @Transactional
    public void enregistrerCommande(CommandeEnregistree message) {
        if (message.commandeId() == null) {
            throw new IllegalArgumentException("commandeId manquant");
        }
        if (colisRepository.existsByIdCommande(message.commandeId())) {
            log.info("Commande {} deja connue : message ignore", message.commandeId());
            return;
        }
        List<LigneColis> lignes = message.lignes() == null ? List.of()
                : message.lignes().stream().map(this::versLigne).toList();
        Colis colis = colisRepository.save(new Colis(message.commandeId(), message.enfantId(),
                message.nom(), message.prenom(), message.zone(), lignes));
        log.info("Colis {} cree pour la commande {}", colis.getIdColis(), colis.getIdCommande());

        // la reservation complete est-elle arrivee avant la commande ?
        if (reservationEnAvanceRepository.existsById(message.commandeId())) {
            reservationEnAvanceRepository.deleteById(message.commandeId());
            preparer(colis);
        }
    }

    /** Tous les cadeaux de la commande sont reserves : le colis est constitue et declare pret. */
    @Transactional
    public void commandeReservee(CommandeReservee message) {
        if (message.commandeId() == null) {
            throw new IllegalArgumentException("commandeId manquant");
        }
        Optional<Colis> colis = colisRepository.findByIdCommande(message.commandeId());
        if (colis.isEmpty()) {
            if (!reservationEnAvanceRepository.existsById(message.commandeId())) {
                reservationEnAvanceRepository.save(new ReservationEnAvance(message.commandeId()));
            }
            log.info("Commande {} reservee avant d'etre connue : reservation memorisee", message.commandeId());
            return;
        }
        if (colis.get().getStatut() != StatutColis.EN_ATTENTE_CADEAUX) {
            log.info("Colis de la commande {} deja {} : message ignore", message.commandeId(), colis.get().getStatut());
            return;
        }
        preparer(colis.get());
    }

    /** Une tournee demarre : les colis embarques ne sont plus sous la responsabilite de Logistique. */
    @Transactional
    public void tourneeDemarree(TourneeDemarree message) {
        if (message.colis() == null) {
            return;
        }
        for (ColisRef ref : message.colis()) {
            Optional<Colis> colis = colisRepository.findByIdCommande(ref.commandeId());
            if (colis.isEmpty()) {
                log.warn("Tournee {} : colis de la commande {} inconnu", message.tourneeId(), ref.commandeId());
            } else if (colis.get().getStatut() == StatutColis.PRET) {
                colis.get().marquerPrisEnCharge();
                colisRepository.save(colis.get());
                log.info("Colis {} pris en charge par la tournee {}", colis.get().getIdColis(), message.tourneeId());
            }
        }
    }

    // ------------------------------------------------------------------ consultations REST

    @Transactional(readOnly = true)
    public List<Colis> lister(StatutColis statut, String zone) {
        return colisRepository.findAll().stream()
                .filter(c -> statut == null || c.getStatut() == statut)
                .filter(c -> zone == null || zone.equalsIgnoreCase(c.getZone()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Colis> parId(Long idColis) {
        return colisRepository.findById(idColis);
    }

    @Transactional(readOnly = true)
    public Optional<Colis> parCommande(Long idCommande) {
        return colisRepository.findByIdCommande(idCommande);
    }

    // ------------------------------------------------------------------ interne

    private LigneColis versLigne(LigneMessage ligne) {
        return new LigneColis(ligne.cadeauId(), ligne.quantite());
    }

    /** Preparation immediate (aucune duree a simuler) puis publication de ColisPret. */
    private void preparer(Colis colis) {
        colis.marquerPret(LocalDateTime.now());
        Colis pret = colisRepository.save(colis);
        ColisPret evenement = new ColisPret(pret.getIdColis(), pret.getIdCommande(), pret.getIdEnfant(), pret.getZone());
        log.info("Colis {} pret (commande {}, zone {})", pret.getIdColis(), pret.getIdCommande(), pret.getZone());
        apresCommit(() -> publisher.publierColisPret(evenement));
    }

    /** On ne publie qu'une fois la transaction validee, pour ne jamais annoncer un colis non enregistre. */
    private void apresCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }
}
