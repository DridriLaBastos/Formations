# Code de retour HTTP:
* 1xx Information
* 2xx Succès
* * 200 OK
* * 201 création
* * 204 équivalent de void en C
* 3xx Redirection
* * Point déplacé de manière permanante
* 4xx Erreur venant de la requête du client
* * 400 impossible de comprendre la requête
* * 401 Non authorizé (mauvaise identification, etc)
* * 403 Le serveur refuse d'autoriser la requête
* * 404 Not Found
* 5xx Erreur venant du serveur
* * 500 erreur interne au serveur

# Types
* get  -> lire une ressource depuis le serveur sans la modifier
* post -> créer une ressource dans le serveur
* put  -> mettre à jour une ressource sur le serveur
* delete -> Supprimer une ressource sur le serveur

# Spring Boot
Spring + configuration + embedded server

Les objets géré par Spring s'appellent des 'beans'

## Architecture en couche
* Presentation Layer -> Presents data and the application features to the user. Controllers exist in this layer
* Service Layer -> Contains business logic.
* Data Access Layer -> Contains repository class. Manage access to the database

Browser <-> Controller <-> Service <-> Repository <-> database

## Requête
servlet dispatcher permet de dispatcher les requête du navigateur il est le coeur de toute applciation Spring MVC. Automatiquement configuré par Spring Boot

## Configuration
L'application spring boot est configuré dans le fichier `application.properties`.
Les valeurs de configuration peuvent aussi être ajoutée en ligne de commande (retrouver l'exemple de comment on fait)
Le fichier peut aussi être écrit au format YAML

Ces deux fichiers sont équivalent

```properties
spring.application.name=ecom-application

spring.h2.console.enabled=true
spring.datasource.url=jdbc:h2:mem:test
```

```yml
spring:
    application:
        name: ecom-application
    h2:
        console:
            enabled: true
    datasource:
        url: jdbc:h2:mem:test
```

__Remarques__
* Avec IntelliJ quand les dépendances sont changées il faut effectuer la manoeuvre suivante : Réglage -> Build, Execution, Deplaiyement -> Compiiler -> Annotation Processor -> Sélectionner Obtain processors from project classpath

_Questions_:
* Dans le cas où le fichier de configuration est écrit en YAML est-ce qu'on peut toujours passer une valeur de configuration avec la même syntaxe en ligne de commande ?

# Liens Utiles
* Logiciel de debugage d'API : https://www.postman.com/
* Configuration d'un projet Spring boot : https://start.spring.io/
* Json format vérificateur : https://jsonlint.com/

# Troubleshooting
* Vu dans windows: dans postman ajouter dans l'en tête la clef "Content-Type": "application/json"

# Notes
## Section 5
* JPA : technologie permettant de transcrire une classe de donnée et leur relation en table et requêtes SQL

## Section 6
### Model Data Transfer Object (DTO)
Permet de faire communiquer des sous-sytème entre eux
(c'est ce que je voulais faire au début en trouvant bizarre qu'il faille envoyer toutes les informations. Encore une fois je me retrouve à avoir la bonne idée tout de suite et ensuite à me rendre compte qu'il y a un design patter associé)

### JPA code parsing
* JPA peut automatiquement créer les reqêtes nécessaire en analysant le nom des méthodes d'un repository
* `findBy<FieldName><Valeur>` -> requête SELECT sur les champs qui ont la valeur demandé
* `@Query(<string>)` comme attribue de fonction permet de spécifier une reqûete JP QL pour faire une requête personnalisée dans la base de donnée en appelanr la fonction

Questions:
* Les conversions de types ne devraient pas dans l'idéal se faire dans le layer repository ?
* Pourquoi le type de l'ID est passé en String dans le UserResponse ? Pour agnostique au type de l'ID utilisé en interne ? Est-ce qu'il ne serait pas plus intéressant de définir un type (équivalent d'un typedef en C) et de garder le typage dans la classe ?
* Le prix total dans un cart ne peut pas être générer automatiquement en SQL quand on ajoute un item ?
* Pourquoi ne pas faire un cartItemResponse pour l'api permettant de récupérer les éléments d'un cart item ?
* Pourquoi EUserRole n'a pas l'annotation Enumerated mais order status l'a ?
* Pourquoi on a besoin de préciser le OneToMany dans la class Order s'il y a déjà le ManyToOne dans la classe OrderItem ?

## Section 7 - Spring Boost Actuators
* Spring Boost Actuators : built-in production ready features to monitor an dmanage the application
* * Ils sont customisable -> on peut créer ses propes endpoints

Actuator généralement utilisé:
* /health: https://docs.spring.io/spring-boot/api/rest/actuator/health.html
* /info: https://docs.spring.io/spring-boot/api/rest/actuator/info.html
* /metrics: https://docs.spring.io/spring-boot/api/rest/actuator/metrics.html
* /loggers: https://docs.spring.io/spring-boot/api/rest/actuator/loggers.html
* /beans: https://docs.spring.io/spring-boot/api/rest/actuator/beans.html
* /shutdowns: https://docs.spring.io/spring-boot/api/rest/actuator/shutdown.html

### Health
Contrôlé dans le fichier de configuration avec la valeur `management.endpoints.endpoint.health.show-details` qui peut prendre les valeurs
* `never` (default)
* `when-authorized`
* `always`

Documentation : https://docs.spring.io/spring-boot/reference/actuator/endpoints.html#actuator.endpoints.health

### Info
N/A

### Logger
Pour changer dynamiquement le niveau de log encoyer une POST à l'adresse `<application>/actuator/loggers/<module>`

avec en body :
```json
{
    "configuredLevel": "<LEVEL>"
}
```

### Shutdown

Pour l'activer il faut envoyer une POST request à l'adresse `<application>/actuator/shutdown`

## Questions:
* Exposer les actuators à internet est dangereux. Comment sélectionner les end-points qui sont exposer à internet ou pas ?

# Section 8 : Docker for Spring Boot

* Utilisation de Paketo Buildpacks pour créer les images Docker qui implémente la spécifiqation Cloud Native Buildpacks
* Command : `./mvnw spring-boot:build-image -Dspring-boot.build-image.imageName=<nom de l'image docker>`

# Section 9 : PostgreSQL

## Configuration
Penser à créer la base de donnée configurée dans le fichier de configuration de l'application

Le mot de passe pour se connecter à la base de donnée peut être passé par une variable d'environnement lors de l'exécution de docker avec le paramètre `-e VAR=<valeur>`

## Network
Les containeurs peuvent communiquer à traver un réseau docker
* Création d'un réseau: `docker network create <name>`
* Dans docker run ajouter le paramètre `--network <name>` pour connecter les containers au même résuea
* Les noms du conteneur sur le réseau correspondent à leur nom :
* * Si 2 conteneurs `a` et `b` sont connectés au même réseau `docker exec a ping b` permet de pinger le conteneur `b` depuis le conteneur `a`

# Section 12

**MongoDB ne travail qu'avec des String pour les ID**

Certains sites proposent l'utilisation de base de donnée gratuitement (service forcément limité)
* MongoDB : https://cloud.mongodb.com/
* Postgres : https://neon.com/

Possibilité de formater la sortie sql de l'application spring avec le réglage suivant :
`spring:datasaource:jpa:properties:hibernate:format_sql: true`

# Section 13 : Spring Boot Configuration

## Environment Management
* Spring boot profiles : Différentes configuration selon le profile d'exécution (prod, test, dev, ...)

### Récupérer les variables de configuration

```java
@Value("${scope1.scope2. ... .name}")
private String var;
```

La valeur de la variable de configuration `scope1.scope2 ... .name` sera mis dans la variable var.
**Attention** : Erreur si la variable n'est pas renseignée dans le fichier de configuration

### Créer des profiles

1. Création du fichier de configuration `application-<profile>.yaml`
1. Création du profile dans le fichier de configuration par défaut `application.yaml`:

```yaml
spring:
  profiles:
    active: <profile>
```

Chargement automatique du fichier de configuration `application-<profile>.yaml` au redémarrage de l'application

_Remarque_: Ce paramètre peut être passé en ligne de commande

### @Value
Utile pour intégrer des valeurs depuis le fichier de configuration, la ligne de commande, des propriétés du système

* Assignation d'une valeur par défaut si non présente dans le fichier de configuration : `@Value("${scope1.scope2. ... .name:<default-value>}")`
* Assignation d'une variable d'environnement : `@Value("${<VAR_NAME>[:<default-value>]}")`
* Substitution d'une variable d'environnement : `<ENV1>_<ENV2>...<ENVn>` est mappé en une configuration `<env1>.<env2>...<envn>`
* Ligne de commande : `java -jar <app_jar_path> --<scope1>.<scope2> ... .<name>=<value>`
* Lava System Properties : `java -jar -D<scope1>.<scope2> ... .<name>=<value> <app_jar_path>`

### .env file

Définir les variables de configuration dans un fichier `.env`:

```conf
<VAR1ENV1_VAR1ENV2...VAR1ENVn>=value1
<VAR2ENV1_VAR2ENV2...VAR2ENVn>=value2
...
<VARmENV1_VARmENV2...VARmENVn>=valuem
```

Les valeurs seront disponible dans l'applciation _**dans la formation le fichier .env est donné en configuration des variables d'environnements dans IntelliJ -> comment le faire en vrai ?**_

### Configuration Order

1. Ligne de commande
1. Java system properties : 
1. OS environment variable
1. fichier de configuration
1. config server
1. attributed default value

## Security and Sensitive Data

### Information sensible en variable d'environnement
Si la variable d'environnement `ENV1_ENV2` est définie, dans le fichier de configuration sa valeur peut être récupérée avec
```yaml
scope1:
    scope2:
    ...
        <name>: ${ENV1_ENV2}
```

### Cryptage / Décryptage avec AES

Le serveur de configuration peut crypter des données en faisant une requête **POST** avec un `Content-Type` **Plain Text** avec les données à crypter dans son body à l'adresse `<application>/encrypt`

L'opération inverse peut être réalisée en envoyant des données à l'adresse `<application>/decrypt`

_Remarque_: Comme toutes les données de configuration la clé peut être donnée comme une variable d'environnement

### Cryptage / Décryptage avec RSA

RSA fonctionne comme un coffre fort :
* clé public pour verrouiller le coffre
* clé privée pour déverrouiller le coffre.

Outil de création de clé fournit avec le jdk : `keytool`

Génération : 
`keytool -genkeypair -alias <alias> -keyalg RSA -dname <AVA format name> -keypass <mdp de la clé> -keystore <fichier où stocker les clés>.jks -storepass <mdp du coffre contenant les clés>`

### Configuration depuis un dépôt privé

Fichier de configuration de l'application:

```yaml
spring:
  cloud:
    config:
      server:
        git:
          uri: <url du dépôt>
          username: <username>
          password: <token>
```

_Remarque_:

* Pour ne pas être mis en dur, les `<username>` et `<token>` peuvent être stockés dans une variable d'environnement
* Pour github le token généré doit avoir la permission 'Contents'

## Consistency and Centralization

### TypeSafety with @ConfigurationProperties

L'annotation `@ConfigurationProperties` permet de mapper un fichier de configuration avec des variables Java en applicant une vérification de type

```Java
@Configuration
@ConfigurationProperties(prefix = "<scope1>.<scope>... .<scopen>")
@Data //To automatically generate getters and setters
public class <ClassName> {
    private <type1> <name1>;
    private <type2> <name2>;
    ...
    private <typen> <namen>;
}
```

```yaml
scope1:
  scope2:
  ...
    scope3:
      name1: <valeur1>
      name2: <valeur2>
      ...
      namen: <valeurn>
```

### Centralization with config server

Spring Cloud Config Server
* Storing configurations
* Serving configurations
* Refreshing configurations
* Easy integration with Spring Boot
* Support for different environments
* Encryption & Decryption

Accessing the file : 

Dans le fichier `application.yaml` du serveur ajouter l'url contenant le fichier de configuration.

Exemple pour un fichier local :

```yaml
spring:
  cloud:
    config:
      server:
        native:
          searchLocations:
            - <chemin1>
            - <chemin2>

```

Dans les chemins ajouter un fichier `config-name.yaml`

Dans la barre de recherche taper `<config-name>/<profile[/label]`

### Charger un fichier de configuration au démarrage
Dans le fichier de configuration de l'application (_**pas celui sur le serveur**_)
```yaml
spring:
  config:
    import: `[optional:]configserver:<address>`
```

Avec optional l'application ne va pas crasher si le fichier de configuration ne peut pas être chargé depuis le serveur

## Dynamic Updates and High Availability

POST resquest à l'adresse pour reconfigurer l'application sans la redémarrer `<config-server>/actuator/refresh`

### RabbitMQ

Exécuter RabbitMQ dans sur un serveur ou une image docker : `docker run -d -it --rm --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management`

Brocker MQTT utilisan RabbitMQ avec un plan gratuit : [Cloud AMQP](https://www.cloudamqp.com/)

Après avoir installé RabbitMQ et démarré un serveur et s'y être connecté : lancer une mise à jour de la configuration en faisant une requête POST à l'adresse `<config-server>/actuator/busrefresh`.

Chaque microservice exposant cet actuator aura sa configuration mise à jour

_Remarque_: Si le fichier de configuration est dans le chemin `classpath:` la synchronisation ne fonctionnera pas. Pour un fichier de configuration local il fut un chemin avec `file:`

## Monitoring and versioning

# Section 14 : Interservice Communication

## RestTemplate (synchronous)

A more modern approach is available using the RestClient API

## OpenFeign (synchronous)

Permet de créer un Client Rest en utilisant des annotations -> très peu de code boilerplate

## REST Client (synchronous)

Considered the most modern way for synchronous communication

## WebClient (asynchronous)

Modern asynchronous

## Comment choisir ?

### Legacy vs New Project
* Pour un projet déjà existant continuer avec ce qui a été fait
* Pour un nouveau projet utiliser les approches les plus modernes

### Synchronous vs Asynchronous
* Pour les appels bloquants : RestClient + Http Interface est le plus pratique et facile
* Pour le non bloquant WebClient surtout en cas de haut parallélisme ou des opérations limités par les Entrées/Sorties

### Style de programmation / Expérience de développement
* Approche déclarative : HttpInterface (OpenFeign fonctionne aussi mais est plus ancien et il vaut mieux privilégier les nouvelles méthodes)

### Pas de solution miracles
* Commencer avec ce qu'on préfère et faire évoluer le projet ensuite

### Recommandation officielle de Spring
* Synchronous : **RestClient** est la méthode la plus moderne et devrait être utilisée pour les nouveaux projets
* Asynchronous : **WebClient** est la méthode la plus moderne et devrait être utilisée pour les nouveaux projets
* (Avec HTTP interface pour le côté déclaratif)

# Section 15 : Service Registery

Permet la découverte dynamique des micro services.

Les services s'enregistrent au démarage et se désenregistrent à leur arrêt.

`http://localhost:8080` -> `http://service0`
`http://localhost:8081` -> `http://service1`
`http://localhost:8082` -> `http://service2`
`http://localhost:8083` -> `http://service2`

Deux instances du même service peuvent tourner en même temps : `http://localhost:8082` et `http://localhost:8083`

Bénéfices:
* Dynamic Service Discovery
* Load Balancing
* Fault Tolerance and Resilience
* Scalability & Elasticity
* Service Monitoring and Health Checks

Netflix Eureka -> Un des registre les plus populaires

_Remarques_:
* `FeignClient` n'a pas besoin de l'annotation `@LoadBalanced` car il s'intègre automatiquement avec le Load Balancer de Spring Boot

`<eureka_address>/eureka/apps` -> Retourne un XML contenant l'ensemble des informations de connection des services enregistrés

`<eureka_address>/eureka/apps/<service_name>` -> Retourne un XML contenant l'ensemble des informations de connection pour le service sélectionné

`<eureka_address>/eureka/apps/<service_name>/<instance_id>` -> Retourne un XML contenant l'ensemble des informations de connection pour l'instance du service sélectionné

# Section 17 : Observability : Logs, Metrics and Tracing

Centralized logging stack :
* `Elasticsearch` + `Kibana` (ELK Stack)
* `Loki` + `Grafana`

## Spring Boot Logging Structure:

`Code` -> `SLF4J` -> `Loging Framework` -> `Log Output`

* `SLF4` (**S**imple **L**oging **F**acade for **J**ava):  Forwards logs to the logging framework
* `Loging Framework` -> Format the log and decides were to send it (`Logback` is the default in Spring Boot)
* `Log Output` -> Console, File, Database, etc...

Pour choisir le niveau de log dans le fichier `application.yaml`

```yaml
logging:
  level:
    root: [TRACE|DEBUG|INFO|WARN|ERROR]
    <package>: [TRACE|DEBUG|INFO|WARN|ERROR]
```

* `root` -> Permet de changer le niveau de log de toute l'application
* `<package>` -> Permet de change le niveau de log uniquement du package sélectionné

Logback Configuration:
* `logging:logback:rollingpolicy:max-file-size: <size>` -> size can be `1KB` / `1MB`
* `logging:logback:rollingpolicy:max-history: <size>`

## Prometheus

Après avoir ajouter et configuré Prometheus au projet les metrics sont accessible à l'endpoint `<application-url>/actuator/prometheus`

Le dashboard Prometheus est disponible à l'adresse `<prometheus-url>:9090`

## Zipkin

Zipkin permet de suivre le chemin emprunté par les requếtes entre les microservices

Le dashboard de zipkin est diponible à l'adresse `<zipkin-server-url>:9411` 

Après avoir Zipkin comme source de donnée dans Grafana, on peut voir les détails d'une requête en particulier en copiant le TraceID affiché par Zipkin dans le champ `Traces` de l'onglet `Queries` du menu `Explore` de Zipkin

# Section 18 : API Gateway

Activer les logs de gateway :
* `logging.level.org.springframework.cloud.gateway.route.RouteDefinitionLocator=INFO`
* `logging.level.org.springframework.cloud.gateway=TRACE`

`@WebFilter` s'applique à toutes les requêtes venant du Web (extérieur de l'application)

## Routes YAML / Java

| Complex Filter | YAML | Java |
| :---: | :---: | :---: |
| Redability | easier for simple routes | more code required |
| Custom logic| Limited | Flexible|

## Port Classique:

* Eureka: 8761

## Get Away Pattern

### Backend for Frontend

```
Desktop -> Gateway1
Mobile  -> Gateway2
```

Gateway1 & Gateway2 reponsibles to redirect request to the right microservice

### Single Entry Point

```
Desktop -> |         | -> Microservice 1
           | Gateway | -> Microservice 2
Mobile  -> |         | -> Microservice 3
```

Gateway redirect the response to each client

### Aggreagation Gateway

```
Desktop -> |         |    |            | -> Microservice 1
           | Gateway | -> | Aggregator | -> Microservice 2
Mobile  -> |         |    |            | -> Microservice 3
```

The aggregator combines all the responses and send back one request to the client

## Best Practices for Gateway

* Use Load Balancing
* Never hard-code the URL
* Implement Authentication & Security
* Handle Errors Gracefully

# Section 19 : Fault tolerence

## Network Failures
* Retry mechanism
* Timeouts
* Fallback

## Service Unavailability
* Circuit Breaker Pattern -> If a service keep failing stop sending message
* Load Balancing -> Multiple instances of the service
* Service Discovery -> Use service discovery tools to find healthy services and avoid calling the broken ones

## High Latency

* Caching -> Store frequently used data in memory (Redis, Hazelcast, ...)
* Asynchronous Processing -> Instead of making the use wait, end the request to a queue and process it in the background (Kafka, RabbitMQ, ...)
* Timeout & Fallback -> If the service is slow, stop waiting and show a default view

## Resilience4J

This a lightweight, easy to integrate with Spring Boot, fault tolerance library with multiple modules :
* RetryModule -> Ne se lance que dans le cas où le service lance une erreur, pas dans le cas où il ne répond pas
* RateLimiter -> Technique pour limiter le trafic sur le réseau
* Bulkhead -> Assigning unique resources to each service so if a resource is not available it don't break the rest of the application
* CircuitBreaker

Quelques options sympas : https://resilience4j.readme.io/docs/retry

```yaml
resilience4j:
  retry:
    instances:
      <name>:
        retryExceptions:
          - <ExceptionClass1>
          - <ExceptionClass2>
          ...
          # Permet de lancer le retry si une de ses exceptions survient
        ignoreException:
          - <ExceptionClass1>
          - <ExceptionClass2>
          ...
          # Ne trigger pas retry si une de ses exceptions survient
```

Pour faire des tests de monté en charge : https://jmeter.apache.org/

## Redis Load Limiter

Pour une raison inconnue dans le tuto la Gateway utilise Redis (cf video [249](https://www.udemy.com/course/java-spring-boot-microservices-with-spring-cloud-k8s-docker/learn/lecture/49585453#overview) )

Pour une raison inconnu dans le tuto implémenter du rate limiting sur la gateway nécessite un nom d'utilisateur (cf video [250 ](https://www.udemy.com/course/java-spring-boot-microservices-with-spring-cloud-k8s-docker/learn/lecture/49585455#overview) 5:30)

Documentation : https://docs.spring.io/spring-cloud-gateway/reference/4.2/spring-cloud-gateway/gatewayfilter-factories/requestratelimiter-factory.html#redis-ratelimiter

Pour lancer redis dans un docker : `docker run -d --name redis -p 6379:6379 redis:latest`

# Communication:
- Request / Response (REST API, HTTP) -> synchronous communication : on system calls another and wait for a reply
- Batch Processing (Nightly data imports, reports) -> When processing a large amount of data
- Message Queue (RabbitMQ, SQS) -> FIFO : one system pushes data to a queue and others pull data from it
- Event Streaming (Kafka, Pulsar) -> Producer sending multiple events and consumer reacting to them

# Section 20 : Async communication

## Message Queue
Permet de stocker des messages pour être consumés.

Si le service de destination n'est pas disponible les informations du message ne sont pas perdues mais reste dans la message queue jusq'à être consumés

* https://www.rabbitmq.com/
* https://aws.amazon.com/fr/sqs/
* https://activemq.apache.org/

**_Architecture:_**

```
|          | -- bindings -> Queue |
| Exchange | -- bindings -> Queue |--> Consumer service
|          | -- bindings -> Queue |
```

* Direct Matching : the message is delivered to a unique Queue (Order Processing, Support Tickets,...)
* Fanout Exchange : broadcast every message o all bound queue (Notifications, Broadcasting, ...)
* Topic Exchngae  : route messages dynamically based on patterns in routing keys (Logging, Event-Driven Systems, ...)
* Header Exchange : route message based on key-value pairs in message headers (Targeted Marketing, Metadata-Based Routing, ...)

AMQP on the cloud with a free plan:
https://www.cloudamqp.com/

# Section 21 : Apache Kafka (Streaming Message)

Open Source distributed Event streaming platform https://kafka.apache.org/

- stream : way of producing and consuming data

```
            |       | -> consumer
producer -> | Kafka |
            |       | -> consumer

```

Kafka is like a WhatsApp group

## Kafka vs RabbitMQ

cf https://www.udemy.com/course/java-spring-boot-microservices-with-spring-cloud-k8s-docker/learn/lecture/49955703#content

| Feature | Kafka | RabbitMQ |
| --- | --- | --- |
| Model | Event Streaming (log based) | Message Queuing |
| Message storage | Keeps all message for a set of time | Deletes message when consumed |
| Consumers | Can read independently | Message removed once delivered |
| Best For | High-Throughput / Real time analytics / data replay | Task Queueing / shirt lived jobs |
| Persistence | Long term storage and replay | Short term delivery |
| Ordering | Order guaranteed in partition | Ordering need to be manually handled |
| Throughput | Very High (designed for streaming big data) | Moderate |
| Use Case | Event sourcing, real-time analytics, data streaming pipeline | Tasks, command, small reliable messages, RPC-style communication |
| Setup | Relatively easy | Heavier (can need zookeeper), some tuning can be needed (might be removed) |

- Kafka : primiary based for pub sub model (one publisher multiple receiver)
- RabbitMQ : primiary based for Queue (one publisher one receiver)

### How to choose ?
- RabbitMQ:
  - fast reliable delivery of small messages (order placed, send email, ...)
  - built in routing logic
  - aknowledge or retry individual message easily
  - building task queue (send SMS, generate PDF,...)
- Kafka
  - Huge volume of data long term (logs, event, metrics, ...)
  - replay events (analytics, rebuilding state, event sourcing, ...)
  - real time data pipelines (stream processing, machine learning ingestion, ...)

## Architecture

* Event: Ne peut pas être lui même, mais peut être n'import quoi qui se passe dans l'application
* Producer: N'importe quoi qui envoie des events à Kafka -> Peuvent être en nombre illimité
* Consumer : N'importe quoi qui consomme un événement envoyé à Kafka -> Peuvent être en nombre infini
* Topics : Des canaux pour séparer les différentes messages -> Peut être séparé en plusieurs partitions
* Partitions : Ségrégation au sein des topics
* Consumer Groups : Ensemble de consomateur qui se partagent les messages reçus dans des partitions (besoin de plus de détails)
* Offset : Indique la position du dernier message lu
* Consumer Rebalancing : Processus automatique qui s'assure que les Consumer reçoivent une part équitable des partitions pour lire les données

## Broker / Cluster /Zookeeper

Il est possible d'avoir plusieurs instance de Kafka en cours d'exécution.

* Broker -> Une instance de Kafka qui s'exécute
* Cluster -> Un ensemble d'instance de Kafka
* Zookeeper -> Gère l'entièreté d'un cluster

## Concepts

* Retention : How log Kafka keeps a messages
* Replication : Kafka keeps copy of messages for safety
* Producer Ack : Ways to confirm a message was successfully sent
* Dead Ketter Queue DLQ : Special place to store failed messages
* Kafka Connect : Tool to connect Kafka with database, cloud, etc
* Kafka Stream : Allows to process data stored inside kafka in real-time

## Execution

(A l'heure du tutorial il faut lancer le zookeeper puis Kafka mais c'est sensé changer dans les futures mise à jour de Kafka)

1. Démarrer le zookeeper : `docker run -d --name zookeeper -p 2181:2181 -e ZOOKEEPER_CLIENT_PORT=2181 -e ZOOKEEPER_TICK_TIME=2000 confluentinc/cp-zookeeper:7.5.0`
1. Démarerer une instance de Kafka : `docker run -d --name kafka -p 9092:9092 -e KAFKA_BROKER_ID=1 -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 --link zookeeper confluentinc/cp-kafka:7.5.0`
1. Créer un topic dans le container : `kafka-topics --create --topic my-topic --bootstrap-server localhost:9092 --partitions 1 replication-factor 1`

## Fonction Interface

Interface avec une seule fonction

Interface prédéfinies par défaut depuis Java 8:
* `Function<InputType, OuputType>` -> Take one input of type `InputType` and returns a value of type `OutputType`
* `Consumer<ConsumedType>` -> Takes one input of type `ConsumedType` and has zero return
* `Supplier<ProducedType>` -> Takes no arguments and returns a value of type `ProducedType`
* `Predicate<TestedType>`  -> Takes a value of type `TestedType`, performs actions on the input instance and returns a `boolean`

## Spring Cloud Stream

Donne une interface générique pour l'envoi de message et s'occupe de l'envoyer ensuite au message broker choisit (Kafka, RabbitMQ, ...)

```
                                                 | -> RabbitMQ 
spring boot application -> | spring cloud stream |
                                                 | -> Kafka
```

L'apparition dans laquel un message est envoyé dépend du hash de la valeur envoyer -> pour switcher de partition générer des valeurs différentes à chaque fois

L'option `spring.parition` de la commande `kafka-console-consumer` permet d'afficher la partition sur laquelle des messages ont été reçu

# Questions:
- Pour moi la FIFO (Rabbit) c'était du streaming est-ce qu'avec RabbitMQ on ne peut pas aussi avoir un producer et plusieurs consumer qui s'reçoivent le même event ? Ce n'est pas exactement le même principe que les bindings ?

# Section 22 : Spring Cloud Function and Spring Cloud Stream

Spring cloud stream permet de créer une abstraction pour l'envoie et la réception de message afin d'utiliser
n'importe quel backend ensuite

Kafka est basé sur des octets alors que RabbitMQ comprends que l'on utilise des objets Java -> pas de besoin de converter pour RabbitMQ

# Section 23 : Security, Authentication and Authorization

* Security : protecting the app, user and data from threats
* Authentication: verifying user identity
* Authorization: what a user is allowed to do 

All of those are handled by an Identity and Access Management
* [Auth0](https://auth0.com/fr) (cloud based (whatever it means), easy to integrate, prend en charge social login)
* [Okta](https://www.okta.com/fr-fr/)
* [Keycloak](https://www.keycloak.org/) (Open Source) -> most popular choice witj Java Spring Boot
* [Firebase Authentication](https://firebase.google.com/docs/auth?hl=fr)

## Keycloak
* Intégration de login avec les réseaux sociaux
* Intégration avec LDAP ou Active Directory
* Support pour OpenID Connect, OAuth 2.O and SAML

Execution with Docker : `docker run -d -p 127.0.0.1:8443:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.6.3 start-dev`

Création d'un admin
* new user -> admin_new
* Credentials -> new password
* Role mapping -> Realm roles -> admin
* resign with admin_new

### Définitions
* Keycloak Server : The main system tha runs everything (the server)
* Realm: A workspace or a group
* Client: An application that connects to Keycloak for login
* Users: Users
* Roles: What a user can do (a permission)
  * roles are assigned **by client** -> A user can be admin on a dashboard but spectator on the modile app
* Identity Provider: A way of connection (Github, Facebook, etc)
* Protocole: Algorithms used be keycloak

### Authentication Protocoles
* OpenID Connect https://openid.net/
  * Modern and used in most Apps
  * Built on top of OAuth2
  * Uses JWT tokens
  * Work with modern apps : React, Angular, Spring Boot, Node, mobile
  * Better for new apps
  * Easier to integrate

* Security Assertion Markup Langage
  * Used in large and legacy systems (specifixaly with Java EE)
  * Based on XML
  * Better for maintaining legacy systems
  * SAP, Oracle, Salesforce

### Setting Up
#### Creating a client

1. Creating an new realm `oauth2-demo`
1. Creating a new client
   1. `Client` -> `Create client`
   1. Client type `OpenID Connect`
   1. Client ID `<any ID | oauth2-authorization-code-flow>`
   1. Next
   1. `Client authentication` -> On | `Direct access grant` -> On
   1. Next
   1. `Valid redirect URIs` : `<client URL>` (app example : `http://localhost:8080/login/oauth2/code/<client id | oauth2-authorization-code-flow>`)
   1. `Valid post logout redirect URIs` : `*` (dumbly followed the tuto)
   1. `Web origin` : `http://localhost:8080` (url of the client)

#### Application Configuration
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          <client-id>:
            client-id: <client-id>
            client-secret: <keycloak -> Client -> Credentials -> Client secret>
            scope: <client permissions>
            authorization-grant-type: <which flow to be used>
            redirect-uri: <Keycloak -> Client -> Valid redirect URIs>
        provider:
          authorization-grant-type:
            issuer-uri: <Keycloak -> Left Panel:Realm Settings -> OpenID Endpoit... -> issuer>

```
## OAuth 2

OAuth 2 is a standard protocole that allows users to grant third-party application access to their information without sharing their passwords

### Client Credentials Flow
**Definition:** OAuth2 flow used when 2 machines (not user) need to communicate with each other

![Client Credentials Flow](images/client-credentials-flow.png)

**Example:**
* machine to machine call
* Backend jobs, cron task (wtf is that ??), microservice communication
* No end-user interaction required

#### Implémentation
2 machines needed : one to simulate a client the other to simulate the resource server containing the secured data

##### Client
1. Créer un realm `oauth2-demo` et le sélectionner
1. Créer un client
   * `Client Type` : `OpenID Connect (default)`
   * `Client ID` : `<client id | oauth2-client-credentials>` -> Next
1. Configurer le client
   * `Client authentication` -> On
   * `Service account roles` -> On
   * Le restte -> Off
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          keycloak-client:
            client-id: <Client ID | oauth2-client-credentials>
            client-secret: <Clients -> Credentials -> Client Secret>
            authorization-grant-type: client_credentials
            scope: openid
        provider:
          keycloak-client:
            token-uri: <Real settings -> OpenID Endpoint Configuration -> token_endpoint>
```
#### Client Server Application
A client server application might be usefull when an application needs to validate a token from an endpoint before making another request

* https://www.jwt.io/ get info from a token

#### Reusing Token
Reusing token might be important because authorization informations can be embeded inside the token and those informations could be important to keep to access the resource from the resource server

### PKCE Flow
#### Presentation
Pronounced "Pixie Flow"

* PKCE stands for Proof Key for Code Exchange

PKCE is useful when the secret cannot be stored safely inside the app (single page applciation, mobile application, etc). It is an extension to OAuth2

![PKCE Flow](images/pkce-flow.png)

#### Implementation

**Keycloack Configuration**
In keycloak create a new client
1. Client Type -> OpenID Connect
1. Client ID -> `<client id | oauth2-pkce-demo>`
1. Next
1. Activate
    1. Standard flow
    1. Direct access grants
1. Deactivate everything else
1. Valid redirect URIs -> `<redirect url for the client | http://localhost:5173/*>`
1. Web origin -> `<url of the client | http://localhost:5173/>`
1. Require PKCE -> On
1. PKCE Method -> S256

**Spring Configuration**
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        # URL from wich to get the JWT token
        jwt:
          issuer-uri: <Keycloak -> Left Panel:Realm Settings -> OpenID Endpoit... -> issuer>
```