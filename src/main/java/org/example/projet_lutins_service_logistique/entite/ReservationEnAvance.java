package org.example.projet_lutins_service_logistique.entite;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

/**
 * "Commande entierement reservee" recue AVANT la commande elle-meme (les deux messages viennent
 * de services differents, leur ordre d'arrivee n'est pas garanti). Elle est memorisee ici puis
 * appliquee des que la commande arrive.
 */
@Entity
public class ReservationEnAvance {

    @Id
    private Long idCommande;

    private LocalDateTime dateReception;

    protected ReservationEnAvance() {
        // requis par JPA
    }

    public ReservationEnAvance(Long idCommande) {
        this.idCommande = idCommande;
        this.dateReception = LocalDateTime.now();
    }

    public Long getIdCommande() { return idCommande; }
    public LocalDateTime getDateReception() { return dateReception; }
}
