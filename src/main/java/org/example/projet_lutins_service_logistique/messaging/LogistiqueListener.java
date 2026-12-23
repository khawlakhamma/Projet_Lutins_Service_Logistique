package org.example.projet_lutins_service_logistique.messaging;

import org.example.projet_lutins_service_logistique.service.ColisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Point d'entree des messages : aiguille chaque message selon sa routing key. */
@Component
public class LogistiqueListener {

    private static final Logger log = LoggerFactory.getLogger(LogistiqueListener.class);

    private final ColisService colisService;

    public LogistiqueListener(ColisService colisService) {
        this.colisService = colisService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void recevoir(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        byte[] corps = message.getBody();
        log.info("Message recu : {}", routingKey);
        try {
            switch (routingKey) {
                case RabbitConfig.RK_COMMANDE_ENREGISTREE ->
                        colisService.enregistrerCommande(Json.lire(corps, CommandeEnregistree.class));
                case RabbitConfig.RK_COMMANDE_RESERVEE ->
                        colisService.commandeReservee(Json.lire(corps, CommandeReservee.class));
                case RabbitConfig.RK_TOURNEE_DEMARREE ->
                        colisService.tourneeDemarree(Json.lire(corps, TourneeDemarree.class));
                default -> log.warn("Routing key inattendue, message ignore : {}", routingKey);
            }
        } catch (RuntimeException e) {
            // message illisible ou incoherent : on ne le rejoue pas indefiniment
            log.error("Message {} rejete : {}", routingKey, e.getMessage());
            throw new AmqpRejectAndDontRequeueException("Message " + routingKey + " rejete", e);
        }
    }
}
