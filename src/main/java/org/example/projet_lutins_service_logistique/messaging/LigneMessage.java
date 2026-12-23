package org.example.projet_lutins_service_logistique.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LigneMessage(String cadeauId, int quantite) {
}
