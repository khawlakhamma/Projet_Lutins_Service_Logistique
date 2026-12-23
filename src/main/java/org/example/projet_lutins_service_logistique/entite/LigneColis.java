package org.example.projet_lutins_service_logistique.entite;

import jakarta.persistence.Embeddable;

/** Un type de cadeau (code du catalogue, ex. OURS) et sa quantite dans le colis. */
@Embeddable
public class LigneColis {

    private String idCadeau;

    private int quantite;

    protected LigneColis() {
        // requis par JPA
    }

    public LigneColis(String idCadeau, int quantite) {
        this.idCadeau = idCadeau;
        this.quantite = quantite;
    }

    public String getIdCadeau() { return idCadeau; }
    public int getQuantite() { return quantite; }
}
