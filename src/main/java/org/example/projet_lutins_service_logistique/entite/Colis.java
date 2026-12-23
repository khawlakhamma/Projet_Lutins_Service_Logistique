package org.example.projet_lutins_service_logistique.entite;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Colis unique d'un enfant (un colis par commande). */
@Entity
public class Colis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idColis;

    /** Identifiant de la commande dans le service Commandes (simple reference, pas de jointure). */
    @Column(nullable = false, unique = true)
    private Long idCommande;

    private Long idEnfant;
    private String nomEnfant;
    private String prenomEnfant;

    /** Code de la zone geographique (AF, EU, AM, AS, OC). */
    private String zone;

    private LocalDateTime datePreparation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutColis statut;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ligne_colis", joinColumns = @JoinColumn(name = "id_colis"))
    private List<LigneColis> lignes = new ArrayList<>();

    protected Colis() {
        // requis par JPA
    }

    public Colis(Long idCommande, Long idEnfant, String nomEnfant, String prenomEnfant,
                 String zone, List<LigneColis> lignes) {
        this.idCommande = idCommande;
        this.idEnfant = idEnfant;
        this.nomEnfant = nomEnfant;
        this.prenomEnfant = prenomEnfant;
        this.zone = zone;
        this.lignes = new ArrayList<>(lignes);
        this.statut = StatutColis.EN_ATTENTE_CADEAUX;
    }

    /** Tous les cadeaux sont reserves : le colis est constitue immediatement. */
    public void marquerPret(LocalDateTime date) {
        if (statut != StatutColis.EN_ATTENTE_CADEAUX) {
            throw new IllegalStateException("Colis " + idColis + " deja " + statut);
        }
        this.statut = StatutColis.PRET;
        this.datePreparation = date;
    }

    /** Une tournee a embarque le colis. */
    public void marquerPrisEnCharge() {
        if (statut != StatutColis.PRET) {
            throw new IllegalStateException("Colis " + idColis + " non pret : " + statut);
        }
        this.statut = StatutColis.PRIS_EN_CHARGE;
    }

    public Long getIdColis() { return idColis; }
    public Long getIdCommande() { return idCommande; }
    public Long getIdEnfant() { return idEnfant; }
    public String getNomEnfant() { return nomEnfant; }
    public String getPrenomEnfant() { return prenomEnfant; }
    public String getZone() { return zone; }
    public LocalDateTime getDatePreparation() { return datePreparation; }
    public StatutColis getStatut() { return statut; }
    public List<LigneColis> getLignes() { return lignes; }
}
