# Renault Vehicle Health Platform — Telemetry Service

## 1. Présentation

Le `telemetry-service` est le point d'entrée de la plateforme Renault Vehicle Health.

Il reçoit les données de télémétrie envoyées par un véhicule, vérifie leur validité, les sauvegarde dans PostgreSQL puis publie un événement Kafka afin de déclencher leur analyse par le microservice `vehicle-analysis-service`.

Ce microservice est responsable de la collecte et de la transmission des données. Il ne réalise pas lui-même le calcul de l'état de santé du véhicule.

## 2. Architecture

### Responsabilités

- Exposer une API REST pour recevoir les données du véhicule.
- Valider les données reçues.
- Persister les données dans PostgreSQL.
- Publier un événement Kafka après l'enregistrement.
- Documenter l'API avec Swagger / OpenAPI.

### Flux fonctionnel

```text
Vehicle / Client
       |
       | POST /api/v1/telemetry
       v
TelemetryController
       |
       v
TelemetryService
       |
       +----------------------+
       |                      |
       v                      v
TelemetryRepository    TelemetryProducer
       |                      |
       v                      v
 PostgreSQL              Kafka
 telemetry_db       telemetry.received
                              |
                              v
                    vehicle-analysis-service
```

### Organisation du code

```text
telemetry-service/
├── src/
│   ├── main/
│   │   ├── java/com/renault/telemetry/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── kafka/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/
│       └── resources/
│           └── application.properties
├── build.gradle
├── settings.gradle
└── README.md
```



## 3. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 21 | Langage |
| Spring Boot 4.2.0 | Framework applicatif |
| Spring WebMVC | API REST |
| Spring Data JPA | Persistance |
| Hibernate | ORM |
| PostgreSQL 16 | Base de données |
| Apache Kafka 4.1.0 | Communication asynchrone |
| Spring Kafka | Producteur Kafka |
| Bean Validation | Validation des entrées |
| Lombok | Réduction du code répétitif |
| Springdoc OpenAPI | Documentation Swagger |
| JUnit 5 | Tests |
| Mockito | Tests unitaires |
| MockMvc | Tests des contrôleurs |
| H2 | Base de données de test |

## 4. Prérequis

- Java JDK 21.
- Docker Desktop.
- Docker Compose.
- IntelliJ IDEA ou un IDE compatible Gradle.

Vérifier les installations :

```powershell
java -version
docker --version
docker compose version
```

Vérifier que Gradle utilise Java 21 dans IntelliJ :

`Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM`

## 5. Infrastructure Docker

L'infrastructure Docker est centralisée dans le dossier `infrastructure` à la racine du projet.

Les conteneurs nécessaires sont :

| Conteneur | Image | Port |
|---|---|---|
| telemetry-db | postgres:16 | 5433 |
| analysis-db | postgres:16 | 5434 |
| renault-kafka | apache/kafka:4.1.0 | 9092 |

### Démarrer l'infrastructure

Depuis la racine du projet :

```powershell
cd infrastructure
docker compose up -d
```

### Vérifier les conteneurs

```powershell
docker compose ps
```

Vérifier les logs :

```powershell
docker compose logs -f telemetry-db
docker compose logs -f renault-kafka
```

### Arrêter l'infrastructure

```powershell
docker compose down
```

Pour supprimer également les volumes et les données persistées :

```powershell
docker compose down -v
```

Attention : cette dernière commande supprime les données PostgreSQL persistées.

## 6. Configuration PostgreSQL

La base de données utilisée par ce microservice est `telemetry_db`.

| Paramètre | Valeur |
|---|---|
| Host | localhost |
| Port | 5433 |
| Database | telemetry_db |
| Username | renault |
| Password | renault123 |

### Se connecter à PostgreSQL

```powershell
docker exec -it telemetry-db psql -U renault -d telemetry_db
```

### Vérifier les tables

Dans PostgreSQL :

```sql
\dt
```

Afficher la structure de la table :

```sql
\d telemetry
```

Afficher les télémétries enregistrées :

```sql
SELECT * FROM telemetry;
```

Afficher les dernières télémétries :

```sql
SELECT *
FROM telemetry
ORDER BY id DESC
LIMIT 10;
```

Quitter PostgreSQL :

```sql
\q
```

## 7. Configuration Kafka

Le microservice publie les événements sur le topic :

```text
telemetry.received
```

La clé Kafka utilisée est le VIN du véhicule.

Cela permet de conserver l'ordre des événements d'un même véhicule dans une même partition.

### Vérifier les topics

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```

### Créer le topic si nécessaire

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic telemetry.received --partitions 1 --replication-factor 1
```

### Consulter les informations du topic

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic telemetry.received
```

### Consommer les événements

Ouvrir un terminal :

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic telemetry.received --from-beginning --property print.key=true
```

Chaque nouvelle télémétrie publiée doit apparaître dans ce terminal.

Pour arrêter le consumer : `Ctrl + C`.

## 8. Démarrer le microservice

Depuis le dossier `telemetry-service` :

```powershell
.\gradlew bootRun
```

Le service démarre sur :

```text
http://localhost:8081
```

### Swagger UI

```text
http://localhost:8081/swagger-ui/index.html
```

Swagger permet de consulter et d'exécuter les endpoints disponibles.

## 9. Tester l'API REST

### 9.1 Endpoint

```http
POST /api/v1/telemetry
```

L'API permet de recevoir les données de télémétrie d'un véhicule, de les sauvegarder dans PostgreSQL et de publier un événement Kafka à destination du microservice d'analyse.

### 9.2 Tester avec Swagger UI

Le projet intègre Swagger UI, qui permet de tester l'API directement depuis une interface web, sans avoir besoin d'utiliser PowerShell.

1. Démarrer `telemetry-service`.
2. Ouvrir l'adresse suivante dans un navigateur :

   http://localhost:8081/swagger-ui/index.html

3. Rechercher l'endpoint `POST /api/v1/telemetry`.
4. Cliquer sur **Try it out**.
5. Remplacer le JSON proposé par l'exemple suivant :

```json
{
  "vin": "VF1ABCD1234567890",
  "mileage": 150000,
  "tirePressure": 1.5,
  "batteryVoltage": 13.0,
  "engineTemperature": 90.0,
  "fuelLevel": 50,
  "errorCodes": ["P0300"],
  "timestamp": "2026-12-08T10:00:00Z"
}
```

6. Cliquer sur **Execute**.

Swagger affiche la réponse HTTP retournée par l'application.

### 9.3 Tester avec PowerShell

Il est également possible d'envoyer une requête HTTP directement depuis PowerShell.

```powershell
$body = @{
    vin = "VF1ABCD1234567890"
    mileage = 150000
    tirePressure = 1.5
    batteryVoltage = 13.0
    engineTemperature = 90.0
    fuelLevel = 50
    errorCodes = @("P0300")
    timestamp = "2026-12-08T10:00:00Z"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8081/api/v1/telemetry" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

### 9.4 Scénario d'exécution attendu

Après l'envoi d'une télémétrie valide, le traitement suit les étapes suivantes :

1. Le contrôleur reçoit la requête HTTP.
2. Les validations des données sont exécutées.
3. La télémétrie est sauvegardée dans PostgreSQL.
4. Le producteur Kafka publie un événement sur le topic `telemetry.received`.
5. Le microservice `vehicle-analysis-service` consomme cet événement et lance l'analyse du véhicule.

La réponse HTTP exacte dépend du contrat défini dans `TelemetryResponse`.

### 9.5 Vérifier la persistance dans PostgreSQL

Se connecter à la base de données :

```powershell
docker exec -it telemetry-db psql -U renault -d telemetry_db
```

Afficher les tables :

```sql
\dt
```

Consulter les cinq dernières télémétries enregistrées :

```sql
SELECT *
FROM telemetry
ORDER BY id DESC
LIMIT 5;
```

Quitter PostgreSQL :

```sql
\q
```

### 9.6 Vérifier la publication Kafka

Pour consulter les événements publiés sur le topic `telemetry.received`, exécuter :

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic telemetry.received --from-beginning --property print.key=true
```

L'événement doit contenir notamment les informations suivantes :

- `telemetryId`
- `vin`
- `mileage`
- `tirePressure`
- `batteryVoltage`
- `engineTemperature`
- `fuelLevel`
- `errorCodes`
- `timestamp`

La clé Kafka correspond au VIN du véhicule.

### 9.7 Tester les validations

Il est également possible de tester les validations en envoyant des données invalides depuis Swagger UI ou PowerShell.

Par exemple, modifier le VIN pour lui donner une longueur incorrecte ou envoyer une valeur négative pour le kilométrage.

Le contrôleur doit rejeter la requête et retourner une erreur de validation, conformément aux règles définies dans le projet.

## 10. Validation des données

La validation est réalisée au niveau des DTOs avec Bean Validation.

Les contrôles doivent notamment garantir :

- Un VIN de longueur valide.
- Des valeurs numériques cohérentes.
- Des champs obligatoires présents.
- Une structure JSON valide.

Les erreurs de validation sont gérées par le mécanisme global de gestion des exceptions du projet.

Il est important de tester les données invalides pour éviter de publier des événements incorrects.

## 11. Tests automatisés

Les tests utilisent JUnit 5, Mockito, MockMvc et H2.

La configuration de test se trouve dans :

```text
src/test/resources/application.properties
```

La base H2 est utilisée pour isoler les tests de la base PostgreSQL locale.

### Lancer tous les tests

Depuis IntelliJ, ouvrir la fenêtre Gradle :

`Tasks → verification → test`

Ou depuis PowerShell :

```powershell
.\gradlew test
```

### Tests implémentés

| Classe | Objectif |
|---|---|
| TelemetryServiceTest | Vérifier la logique du service |
| TelemetryProducerTest | Vérifier la publication Kafka |
| TelemetryControllerTest | Vérifier les endpoints et validations |
| TelemetryIntegrationTest | Vérifier le flux applicatif |
| TelemetryKafkaIntegrationTest | Vérifier l'intégration Kafka |

Le projet dispose de 11 tests confirmés comme réussis au cours du développement.

## 12. Scénarios de tests fonctionnels

### Scénario 1 — Réception d'une télémétrie valide

1. Envoyer une requête POST.
2. Vérifier le succès de la réponse HTTP.
3. Vérifier l'enregistrement dans PostgreSQL.
4. Vérifier la publication de l'événement Kafka.

Résultat attendu : la télémétrie est persistée et l'événement est publié.

### Scénario 2 — VIN invalide

1. Envoyer une télémétrie avec un VIN invalide.
2. Vérifier la réponse HTTP d'erreur.
3. Vérifier qu'aucun événement n'est publié pour cette requête.

Résultat attendu : la requête est rejetée avant la persistance et la publication.

### Scénario 3 — Vérification de la communication asynchrone

1. Démarrer Kafka.
2. Démarrer un consumer sur `telemetry.received`.
3. Envoyer une télémétrie.
4. Observer le message reçu.

Résultat attendu : l'événement JSON est disponible dans Kafka avec le VIN comme clé.

## 13. Résumé

Le `telemetry-service` est responsable de la réception, de la validation, de la persistance et de la publication des données véhicule.

Il constitue le point d'entrée de l'architecture événementielle de la plateforme Renault Vehicle Health.
