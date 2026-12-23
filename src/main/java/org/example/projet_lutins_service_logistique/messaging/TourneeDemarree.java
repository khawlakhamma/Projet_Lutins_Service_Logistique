package org.example.projet_lutins_service_logistique.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Recu de Transport (transport.tournee.demarree). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TourneeDemarree(Long tourneeId, String zone, List<ColisRef> colis) {
}
