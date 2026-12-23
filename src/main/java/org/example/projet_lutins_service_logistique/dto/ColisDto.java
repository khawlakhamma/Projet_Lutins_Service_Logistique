package org.example.projet_lutins_service_logistique.dto;

import org.example.projet_lutins_service_logistique.entite.Colis;
import org.example.projet_lutins_service_logistique.entite.StatutColis;

import java.time.LocalDateTime;
import java.util.List;

public record ColisDto(Long idColis, Long idCommande, Long idEnfant, String nomEnfant, String prenomEnfant,
                       String zone, StatutColis statut, LocalDateTime datePreparation, List<LigneDto> lignes) {

    public record LigneDto(String idCadeau, int quantite) {
    }

    public static ColisDto de(Colis colis) {
        return new ColisDto(colis.getIdColis(), colis.getIdCommande(), colis.getIdEnfant(),
                colis.getNomEnfant(), colis.getPrenomEnfant(), colis.getZone(), colis.getStatut(),
                colis.getDatePreparation(),
                colis.getLignes().stream().map(l -> new LigneDto(l.getIdCadeau(), l.getQuantite())).toList());
    }
}
