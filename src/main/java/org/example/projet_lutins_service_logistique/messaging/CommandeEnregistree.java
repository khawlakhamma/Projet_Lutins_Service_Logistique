package org.example.projet_lutins_service_logistique.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Recu de Commandes (commandes.commande.enregistree). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CommandeEnregistree(Long commandeId, Long enfantId, String nom, String prenom,
                                  String zone, List<LigneMessage> lignes) {
}
