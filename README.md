# Projet_Lutins_Service_Logistique

Service **Logistique** du projet EAI « La fabrique du Père Noël » (Spring Boot 4.2.1, Java 17).
Il constitue **un colis unique par enfant** dès que tous les cadeaux de sa commande sont réservés, puis le met à disposition du service Transport. Il ne tient pas compte des blocages de zone : il continue à préparer les colis.

## Lancer le service

```bash
docker compose up -d        # RabbitMQ : AMQP 5672, console http://localhost:15672 (guest / guest)
./mvnw spring-boot:run      # le service écoute sur http://localhost:8085
./mvnw test                 # tests unitaires (pas besoin de RabbitMQ)
```

La base H2 du service est dans `./data/logistique` (ignorée par Git). Aucun accès aux données des autres services : tout passe par des messages.

## Messages AMQP

Exchange `noel.events` (topic, durable) · file du service `q.logistique` (durable). Messages en JSON (`application/json`, persistants).

| Sens | Routing key | Message | Contenu | Effet |
|---|---|---|---|---|
| reçoit (Commandes) | `commandes.commande.enregistree` | `CommandeEnregistree` | `commandeId`, `enfantId`, `nom`, `prenom`, `zone`, `lignes[{cadeauId, quantite}]` | crée le colis `EN_ATTENTE_CADEAUX` |
| reçoit (Stocks) | `stocks.commande.reservee` | `CommandeReservee` | `commandeId` | colis `PRET` + publie `ColisPret` |
| reçoit (Transport) | `transport.tournee.demarree` | `TourneeDemarree` | `tourneeId`, `zone`, `colis[{colisId, commandeId}]` | colis `PRIS_EN_CHARGE` |
| publie (→ Transport, Commandes) | `logistique.colis.pret` | `ColisPret` | `colisId`, `commandeId`, `enfantId`, `zone` | |

Propriétés des messages publiés : `message_id` (UUID), `correlation_id` (= `commandeId`), `type` (nom du message), `timestamp`, `delivery_mode` persistant.

Points de conception :
- **Ordre non garanti** : `CommandeReservee` peut arriver avant `CommandeEnregistree` (deux services différents). La réservation est alors mémorisée (`ReservationEnAvance`) et appliquée à l'arrivée de la commande.
- **Idempotence** : un message reçu deux fois ne crée ni second colis ni second `ColisPret`.
- **Publication après validation** de la transaction : `ColisPret` n'est jamais annoncé pour un colis non enregistré.
- Les messages sont lus et écrits en octets JSON (classe `Json`), sans dépendre des en-têtes de type Java de Spring AMQP : chaque service peut avoir ses propres classes de messages.

## API REST (consultation)

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/colis?statut=PRET&zone=EU` | liste des colis (filtres facultatifs) |
| GET | `/colis/{idColis}` | un colis |
| GET | `/colis/commande/{idCommande}` | le colis d'une commande |

Statuts : `EN_ATTENTE_CADEAUX` → `PRET` → `PRIS_EN_CHARGE`. Zones : `AF`, `EU`, `AM`, `AS`, `OC`. Codes cadeaux : ceux de l'énumération `Catalogue` du service Commandes.

## Tester à la main sans les autres services

Dans la console RabbitMQ (http://localhost:15672), exchange `noel.events` → *Publish message* :

1. routing key `commandes.commande.enregistree`, payload
   `{"commandeId":1,"enfantId":10,"nom":"Durand","prenom":"Lea","zone":"EU","lignes":[{"cadeauId":"OURS","quantite":2}]}`
2. routing key `stocks.commande.reservee`, payload `{"commandeId":1}`
3. `GET http://localhost:8085/colis/commande/1` → statut `PRET`, et un message `ColisPret` est publié sur `noel.events`.
