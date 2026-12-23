package org.example.projet_lutins_service_logistique.entite;

public enum StatutColis {
    /** Commande connue, tous les cadeaux ne sont pas encore reserves. */
    EN_ATTENTE_CADEAUX("En attente de cadeaux"),
    /** Colis constitue et mis a disposition du service Transport. */
    PRET("Colis prêt"),
    /** Colis pris en charge par une tournee : fin de la responsabilite de Logistique. */
    PRIS_EN_CHARGE("Pris en charge par Transport");

    private final String libelle;

    StatutColis(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
