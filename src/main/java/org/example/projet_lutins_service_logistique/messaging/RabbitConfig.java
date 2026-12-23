package org.example.projet_lutins_service_logistique.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Topologie RabbitMQ du service Logistique : un exchange commun, une file propre au service. */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "noel.events";
    public static final String QUEUE = "q.logistique";

    // Messages consommes
    public static final String RK_COMMANDE_ENREGISTREE = "commandes.commande.enregistree";
    public static final String RK_COMMANDE_RESERVEE = "stocks.commande.reservee";
    public static final String RK_TOURNEE_DEMARREE = "transport.tournee.demarree";

    // Message publie
    public static final String RK_COLIS_PRET = "logistique.colis.pret";

    @Bean
    public TopicExchange noelEvents() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue queueLogistique() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding bindingCommandeEnregistree(Queue queueLogistique, TopicExchange noelEvents) {
        return BindingBuilder.bind(queueLogistique).to(noelEvents).with(RK_COMMANDE_ENREGISTREE);
    }

    @Bean
    public Binding bindingCommandeReservee(Queue queueLogistique, TopicExchange noelEvents) {
        return BindingBuilder.bind(queueLogistique).to(noelEvents).with(RK_COMMANDE_RESERVEE);
    }

    @Bean
    public Binding bindingTourneeDemarree(Queue queueLogistique, TopicExchange noelEvents) {
        return BindingBuilder.bind(queueLogistique).to(noelEvents).with(RK_TOURNEE_DEMARREE);
    }
}
