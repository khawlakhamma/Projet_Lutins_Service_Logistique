package org.example.projet_lutins_service_logistique.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ColisPret(Long colisId, Long commandeId, Long enfantId, String zone) {
}
