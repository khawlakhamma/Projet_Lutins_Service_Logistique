package org.example.projet_lutins_service_logistique.controller;

import org.example.projet_lutins_service_logistique.dto.ColisDto;
import org.example.projet_lutins_service_logistique.entite.StatutColis;
import org.example.projet_lutins_service_logistique.service.ColisService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Consultation des colis (les colis sont crees uniquement par messages). */
@RestController
@RequestMapping("/colis")
public class ColisController {

    private final ColisService colisService;

    public ColisController(ColisService colisService) {
        this.colisService = colisService;
    }

    /** GET /colis?statut=PRET&zone=EU (filtres facultatifs). */
    @GetMapping
    public List<ColisDto> lister(@RequestParam(required = false) StatutColis statut,
                                 @RequestParam(required = false) String zone) {
        return colisService.lister(statut, zone).stream().map(ColisDto::de).toList();
    }

    @GetMapping("/{idColis}")
    public ColisDto parId(@PathVariable Long idColis) {
        return colisService.parId(idColis).map(ColisDto::de)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Colis " + idColis + " inconnu"));
    }

    @GetMapping("/commande/{idCommande}")
    public ColisDto parCommande(@PathVariable Long idCommande) {
        return colisService.parCommande(idCommande).map(ColisDto::de)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aucun colis pour la commande " + idCommande));
    }
}
