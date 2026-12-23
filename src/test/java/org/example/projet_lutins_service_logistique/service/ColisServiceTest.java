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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColisServiceTest {

    @Mock
    private ColisRepository colisRepository;
    @Mock
    private ReservationEnAvanceRepository reservationEnAvanceRepository;
    @Mock
    private EvenementPublisher publisher;

    private ColisService service;

    @BeforeEach
    void init() {
        // save() renvoie l'objet recu, comme le ferait JPA
        lenient().when(colisRepository.save(any(Colis.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new ColisService(colisRepository, reservationEnAvanceRepository, publisher);
    }

    private CommandeEnregistree commande() {
        return new CommandeEnregistree(1L, 10L, "Durand", "Lea", "EU",
                List.of(new LigneMessage("OURS", 2), new LigneMessage("TRAIN", 1)));
    }

    private Colis colisEnAttente() {
        return new Colis(1L, 10L, "Durand", "Lea", "EU", List.of(new LigneColis("OURS", 2)));
    }

    @Test
    void commandeEnregistree_creeUnColisEnAttenteSansRienPublier() {
        when(colisRepository.existsByIdCommande(1L)).thenReturn(false);
        when(reservationEnAvanceRepository.existsById(1L)).thenReturn(false);

        service.enregistrerCommande(commande());

        ArgumentCaptor<Colis> saved = ArgumentCaptor.forClass(Colis.class);
        verify(colisRepository).save(saved.capture());
        assertEquals(StatutColis.EN_ATTENTE_CADEAUX, saved.getValue().getStatut());
        assertEquals("EU", saved.getValue().getZone());
        assertEquals(2, saved.getValue().getLignes().size());
        verify(publisher, never()).publierColisPret(any());
    }

    @Test
    void commandeEnregistree_dejaConnue_estIgnoree() {
        when(colisRepository.existsByIdCommande(1L)).thenReturn(true);

        service.enregistrerCommande(commande());

        verify(colisRepository, never()).save(any());
    }

    @Test
    void commandeReservee_constitueLeColisEtPublieColisPret() {
        Colis colis = colisEnAttente();
        when(colisRepository.findByIdCommande(1L)).thenReturn(Optional.of(colis));

        service.commandeReservee(new CommandeReservee(1L));

        assertEquals(StatutColis.PRET, colis.getStatut());
        assertNotNull(colis.getDatePreparation());
        ArgumentCaptor<ColisPret> evt = ArgumentCaptor.forClass(ColisPret.class);
        verify(publisher).publierColisPret(evt.capture());
        assertEquals(1L, evt.getValue().commandeId());
        assertEquals(10L, evt.getValue().enfantId());
        assertEquals("EU", evt.getValue().zone());
    }

    @Test
    void commandeReservee_deuxFois_necreePasDeDoublon() {
        Colis colis = colisEnAttente();
        when(colisRepository.findByIdCommande(1L)).thenReturn(Optional.of(colis));

        service.commandeReservee(new CommandeReservee(1L));
        service.commandeReservee(new CommandeReservee(1L));

        verify(publisher).publierColisPret(any()); // une seule fois
    }

    @Test
    void commandeReservee_avantLaCommande_estMemorisee() {
        when(colisRepository.findByIdCommande(1L)).thenReturn(Optional.empty());
        when(reservationEnAvanceRepository.existsById(1L)).thenReturn(false);

        service.commandeReservee(new CommandeReservee(1L));

        verify(reservationEnAvanceRepository).save(any(ReservationEnAvance.class));
        verify(publisher, never()).publierColisPret(any());
    }

    @Test
    void commandeEnregistree_apresSaReservation_estPreparee() {
        when(colisRepository.existsByIdCommande(1L)).thenReturn(false);
        when(reservationEnAvanceRepository.existsById(1L)).thenReturn(true);

        service.enregistrerCommande(commande());

        verify(reservationEnAvanceRepository).deleteById(1L);
        verify(publisher).publierColisPret(any(ColisPret.class));
    }

    @Test
    void tourneeDemarree_priseEnChargeDesColisPrets_etIgnoreLesInconnus() {
        Colis colis = colisEnAttente();
        colis.marquerPret(java.time.LocalDateTime.now());
        when(colisRepository.findByIdCommande(1L)).thenReturn(Optional.of(colis));
        when(colisRepository.findByIdCommande(99L)).thenReturn(Optional.empty());

        service.tourneeDemarree(new TourneeDemarree(5L, "EU",
                List.of(new ColisRef(100L, 1L), new ColisRef(999L, 99L))));

        assertEquals(StatutColis.PRIS_EN_CHARGE, colis.getStatut());
    }
}
