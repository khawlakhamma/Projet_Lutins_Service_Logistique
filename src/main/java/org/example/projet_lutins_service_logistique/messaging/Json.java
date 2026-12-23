package org.example.projet_lutins_service_logistique.messaging;

import tools.jackson.databind.json.JsonMapper;

/**
 * Serialisation JSON des messages. Les messages sont envoyes et lus "a la main" (octets JSON) :
 * on ne depend donc pas des en-tetes de type Java de Spring AMQP, qui different d'un service a
 * l'autre (chaque service a ses propres classes de messages).
 */
public final class Json {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private Json() {
    }

    public static byte[] ecrire(Object objet) {
        return MAPPER.writeValueAsBytes(objet);
    }

    public static <T> T lire(byte[] json, Class<T> type) {
        return MAPPER.readValue(json, type);
    }
}
