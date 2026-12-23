package org.example.projet_lutins_service_logistique.messaging;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTest {

    @Test
    void lireUnMessageRecu_ignoreLesChampsInconnus() {
        String json = "{\"commandeId\":7,\"enfantId\":3,\"nom\":\"Durand\",\"prenom\":\"Lea\",\"zone\":\"EU\","
                + "\"lignes\":[{\"cadeauId\":\"OURS\",\"quantite\":2}],\"champInconnu\":\"x\"}";

        CommandeEnregistree message = Json.lire(json.getBytes(StandardCharsets.UTF_8), CommandeEnregistree.class);

        assertEquals(7L, message.commandeId());
        assertEquals("EU", message.zone());
        assertEquals("OURS", message.lignes().get(0).cadeauId());
        assertEquals(2, message.lignes().get(0).quantite());
    }

    @Test
    void ecrireUnMessage_puisLeRelire() {
        ColisPret colisPret = new ColisPret(1L, 7L, 3L, "EU");

        ColisPret relu = Json.lire(Json.ecrire(colisPret), ColisPret.class);

        assertEquals(colisPret, relu);
    }
}
