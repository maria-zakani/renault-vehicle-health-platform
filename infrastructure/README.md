# Renault Vehicle Health Platform

## 1. Présentation du projet

La **Renault Vehicle Health Platform** est une plateforme distribuée permettant de recevoir, traiter et analyser les données de télémétrie des véhicules afin d'évaluer leur état de santé.

Le projet repose sur une architecture composée de deux microservices Spring Boot qui communiquent de manière asynchrone à travers Apache Kafka.

La plateforme permet notamment de :

- Recevoir les données de télémétrie des véhicules.
- Enregistrer les données dans PostgreSQL.
- Transmettre les événements de télémétrie via Kafka.
- Calculer un Health Score pour chaque véhicule.
- Détecter les anomalies et générer des alertes.
- Prendre en compte les campagnes de rappel (recalls).
- Simuler une API externe de rappels avec WireMock.
- Consulter les rapports de santé et les alertes via des API REST.

## 2. Architecture globale

La plateforme est composée de deux microservices indépendants et de plusieurs composants d'infrastructure.

### 2.1 Telemetry Service

Le `telemetry-service` est responsable de la réception des données de télémétrie.

Ses principales responsabilités sont :

- Exposer une API REST pour recevoir les données des véhicules.
- Valider les données reçues.
- Persister les télémétries dans PostgreSQL.
- Publier un événement Kafka après l'enregistrement de la télémétrie.

### 2.2 Vehicle Analysis Service

Le `vehicle-analysis-service` est responsable du traitement et de l'analyse des données.

Ses principales responsabilités sont :

- Consommer les événements Kafka.
- Récupérer les campagnes de rappel du véhicule.
- Calculer le Health Score.
- Détecter les anomalies.
- Générer et sauvegarder les alertes.
- Persister les résultats d'analyse.
- Exposer des API REST pour consulter les résultats.

### 2.3 Infrastructure

L'infrastructure repose sur les composants suivants :

- **PostgreSQL** : stockage des télémétries, analyses et alertes.
- **Apache Kafka** : communication asynchrone entre les microservices.
- **WireMock** : simulation de l'API externe de campagnes de rappel.

### 2.4 Flux de communication

```text
                 Vehicle / Client
                        |
                        v
              Telemetry Service
                  Port 8081
                        |
                        v
                   Validation
                        |
                        v
                  PostgreSQL
                 telemetry_db
                        |
                        v
                  Kafka Producer
                        |
                        v
              Kafka: telemetry.received
                        |
                        v
               Telemetry Consumer
                        |
                        v
             Vehicle Analysis Service
                  Port 8082
                        |
             +----------+----------+
             |                     |
             v                     v
       HealthScoreCalculator  RecallCampaignClient
             |                     |
             |                     v
             |                  WireMock
             |                  Port 8089
             |                     |
             |                     v
             |                Mock Recall API
             |                     |
             +----------+----------+
                        |
                        v
               AlertDetectionService
                        |
                        v
                   PostgreSQL
                  analysis_db
                        |
                        v
                VehicleQueryService
                        |
                        v
               VehicleQueryController
                        |
             +----------+----------+
             |                     |
             v                     v
        Health Report             Alerts
```

La communication entre les deux microservices est asynchrone : le `telemetry-service` publie un événement Kafka et le `vehicle-analysis-service` le consomme indépendamment.

L'utilisation de WireMock permet de simuler les réponses de l'API externe de rappels sans dépendre d'un service réel.

## 3. Structure du projet

```text
renault-vehicle-health-platform/
│
├── infrastructure/
│   └── docker-compose.yml
│
├── telemetry-service/
│   ├── src/
│   ├── build.gradle
│   ├── settings.gradle
│   └── README.md
│
├── vehicle-analysis-service/
│   ├── src/
│   ├── build.gradle
│   ├── settings.gradle
│   └── README.md
│
└── README.md
```

Chaque microservice possède son propre code source, sa configuration Gradle, ses tests et sa documentation.

Le dossier `infrastructure` contient la configuration Docker Compose utilisée pour démarrer les composants techniques partagés.

## 4. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 21 | Langage de programmation |
| Spring Boot 4.2.0 | Framework backend |
| Spring WebMVC | API REST |
| Spring Data JPA | Persistance des données |
| Hibernate | ORM |
| PostgreSQL 16 | Bases de données |
| Apache Kafka 4.1.0 | Communication événementielle |
| Spring Kafka | Producteur et consommateur Kafka |
| Spring RestClient | Communication avec l'API de rappels |
| WireMock | Simulation de l'API externe de rappels |
| Lombok | Réduction du code répétitif |
| Springdoc OpenAPI | Documentation Swagger |
| Gradle | Gestion des dépendances et builds |
| JUnit 5 | Tests unitaires |
| Mockito | Tests avec mocks |
| MockMvc | Tests des API REST |
| Embedded Kafka | Tests Kafka |
| H2 | Base de données de test |
| Awaitility | Attente des traitements asynchrones |
| Docker Compose | Gestion de l'infrastructure |

## 5. Prérequis

Avant de démarrer le projet, les outils suivants doivent être installés :

- Java JDK 21.
- Docker Desktop.
- Docker Compose.
- IntelliJ IDEA ou un IDE compatible Gradle.
- PowerShell pour les commandes présentées dans cette documentation.

Vérifier les installations :

```powershell
java -version
docker --version
docker compose version
```

Dans IntelliJ, vérifier que Gradle utilise bien Java 21 :

`Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM`

## 6. Infrastructure Docker

Les deux microservices utilisent une infrastructure partagée composée de PostgreSQL, Kafka et WireMock.

### 6.1 Démarrer l'infrastructure

Depuis la racine du projet :

```powershell
cd infrastructure
docker compose up -d
```

Vérifier les conteneurs :

```powershell
docker compose ps
```

### 6.2 Services et ports

| Service | Conteneur | Port local |
|---|---|---:|
| Telemetry PostgreSQL | telemetry-db | 5433 |
| Analysis PostgreSQL | analysis-db | 5434 |
| Apache Kafka | renault-kafka | 9092 |
| WireMock | wiremock | 8089 |

### 6.3 Consulter les logs

```powershell
docker compose logs -f telemetry-db
docker compose logs -f analysis-db
docker compose logs -f renault-kafka
docker compose logs -f wiremock
```

### 6.4 Arrêter l'infrastructure

```powershell
docker compose down
```

Pour supprimer également les volumes et les données persistées :

```powershell
docker compose down -v
```

Attention : cette dernière commande supprime les données stockées dans les volumes PostgreSQL.

### 6.5 WireMock — Simulation de l'API de rappels

WireMock permet de simuler l'API externe de campagnes de rappel utilisée par `vehicle-analysis-service`.

Le client `RecallCampaignClient` communique avec WireMock à travers l'URL configurée dans `application.properties` :

```properties
recall-api.base-url=http://localhost:8089
```

L'endpoint appelé par le client est :

```http
GET /api/v1/recalls/{vin}
```

WireMock permet de configurer des réponses simulées pour différents VIN et différentes campagnes de rappel.

Les scénarios de démonstration peuvent notamment inclure :

- Une campagne de rappel active et critique.
- Une campagne de rappel active avec une sévérité faible.
- Un véhicule sans campagne de rappel.

Pour consulter les mappings enregistrés dans WireMock :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

Pour vérifier que WireMock est accessible :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/health" `
    -Method GET
```

Les mappings doivent être enregistrés dans WireMock avant de lancer les scénarios qui dépendent des réponses simulées.

## 7. Bases de données

La plateforme utilise deux bases PostgreSQL indépendantes afin de séparer les responsabilités des microservices.

### 7.1 Telemetry Database

| Paramètre | Valeur |
|---|---|
| Database | telemetry_db |
| Host | localhost |
| Port | 5433 |
| Username | renault |
| Password | renault123 |
| Table principale | telemetry |

Connexion :

```powershell
docker exec -it telemetry-db psql -U renault -d telemetry_db
```

Consulter les données :

```sql
SELECT *
FROM telemetry
ORDER BY id DESC
LIMIT 10;
```

### 7.2 Analysis Database

| Paramètre | Valeur |
|---|---|
| Database | analysis_db |
| Host | localhost |
| Port | 5434 |
| Username | renault |
| Password | renault123 |
| Tables principales | vehicle_analysis, vehicle_alert |

Connexion :

```powershell
docker exec -it analysis-db psql -U renault -d analysis_db
```

Consulter les analyses :

```sql
SELECT *
FROM vehicle_analysis
ORDER BY analysis_date DESC;
```

Consulter les alertes :

```sql
SELECT *
FROM vehicle_alert
ORDER BY detected_at DESC;
```

Pour quitter PostgreSQL :

```sql
\q
```

Les noms physiques des tables dépendent de la stratégie de nommage Hibernate configurée.

## 8. Communication Kafka

Kafka assure la communication asynchrone entre les deux microservices.

### Topic utilisé

```text
telemetry.received
```

### Consumer group

```text
vehicle-analysis-group
```

Le producteur publie un événement contenant les informations de télémétrie du véhicule.

Le VIN est utilisé comme clé Kafka afin de conserver une clé métier cohérente pour les événements.

### Vérifier les topics

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```

### Décrire le topic

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic telemetry.received
```

### Vérifier les consumer groups

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --list
```

### Vérifier les offsets et le lag

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group vehicle-analysis-group
```

### Lire les événements publiés

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic telemetry.received --from-beginning --property print.key=true
```

## 9. Démarrage des microservices

L'ordre recommandé est le suivant :

1. Démarrer Docker Compose.
2. Vérifier que WireMock est accessible et que ses mappings sont chargés.
3. Démarrer le `telemetry-service`.
4. Démarrer le `vehicle-analysis-service`.

### 9.1 Démarrer Telemetry Service

Dans un terminal :

```powershell
cd telemetry-service
.\gradlew bootRun
```

Le service est accessible sur :

```text
http://localhost:8081
```

Swagger UI :

http://localhost:8081/swagger-ui/index.html

### 9.2 Démarrer Vehicle Analysis Service

Dans un deuxième terminal :

```powershell
cd vehicle-analysis-service
.\gradlew bootRun
```

Le service est accessible sur :

```text
http://localhost:8082
```

Swagger UI :

http://localhost:8082/swagger-ui/index.html

### 9.3 Vérifier les services

| Microservice | Port | Swagger UI |
|---|---:|---|
| telemetry-service | 8081 | http://localhost:8081/swagger-ui/index.html |
| vehicle-analysis-service | 8082 | http://localhost:8082/swagger-ui/index.html |

## 10. Scénario complet de démonstration

Ce scénario permet de vérifier le fonctionnement de la plateforme de bout en bout.

### Étape 1 — Démarrer l'infrastructure

```powershell
cd infrastructure
docker compose up -d
docker compose ps
```

Vérifier que PostgreSQL, Kafka et WireMock sont opérationnels.

### Étape 2 — Vérifier WireMock

Vérifier que WireMock est accessible :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/health" `
    -Method GET
```

Consulter les mappings :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

Vérifier que les mappings nécessaires au scénario de démonstration sont présents.

### Étape 3 — Démarrer Telemetry Service

Dans un premier terminal :

```powershell
cd telemetry-service
.\gradlew bootRun
```

### Étape 4 — Démarrer Vehicle Analysis Service

Dans un deuxième terminal :

```powershell
cd vehicle-analysis-service
.\gradlew bootRun
```

### Étape 5 — Observer les événements Kafka

Dans un troisième terminal :

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic telemetry.received --from-beginning --property print.key=true
```

### Étape 6 — Envoyer une télémétrie

Ouvrir Swagger UI :

http://localhost:8081/swagger-ui/index.html

Sélectionner `POST /api/v1/telemetry`, cliquer sur **Try it out**, puis envoyer l'exemple suivant :

```json
{
  "vin": "VF1INTEGRATION01",
  "mileage": 150000,
  "tirePressure": 1.5,
  "batteryVoltage": 13.0,
  "engineTemperature": 90.0,
  "fuelLevel": 50,
  "errorCodes": ["P0300"],
  "timestamp": "2026-12-08T10:00:00Z"
}
```

Il est également possible d'envoyer cette requête depuis PowerShell :

```powershell
$body = @{
    vin = "VF1INTEGRATION01"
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

### Étape 7 — Vérifier la publication Kafka

Dans le terminal Kafka, vérifier que l'événement correspondant au VIN `VF1INTEGRATION01` a été publié.

### Étape 8 — Vérifier le traitement de l'événement

Dans les logs de `vehicle-analysis-service`, vérifier les messages correspondant à la réception et à l'analyse de la télémétrie.

Exemple de logs :

```text
========== TELEMETRY RECEIVED ==========
VIN: VF1INTEGRATION01
========== ANALYSIS COMPLETED ==========
VIN: VF1INTEGRATION01
Health Score: 75
========================================
```

Le service récupère également les campagnes de rappel simulées par WireMock avant de finaliser l'analyse.

### Étape 9 — Vérifier la persistance

Dans la base `telemetry_db` :

```sql
SELECT *
FROM telemetry
WHERE vin = 'VF1INTEGRATION01'
ORDER BY id DESC;
```

Dans la base `analysis_db` :

```sql
SELECT *
FROM vehicle_analysis
WHERE vin = 'VF1INTEGRATION01'
ORDER BY analysis_date DESC;
```

Consulter également les alertes :

```sql
SELECT *
FROM vehicle_alert
WHERE vin = 'VF1INTEGRATION01'
ORDER BY detected_at DESC;
```

### Étape 10 — Consulter le rapport de santé

Ouvrir Swagger UI :

http://localhost:8082/swagger-ui/index.html

Sélectionner `GET /api/v1/vehicles/{vin}/health-report`, cliquer sur **Try it out**, renseigner `VF1INTEGRATION01`, puis cliquer sur **Execute**.

Alternative PowerShell :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/vehicles/VF1INTEGRATION01/health-report" `
    -Method GET
```

### Étape 11 — Consulter les alertes

Depuis Swagger UI, sélectionner `GET /api/v1/vehicles/{vin}/alerts`, renseigner le VIN et cliquer sur **Execute**.

Alternative PowerShell :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/vehicles/VF1INTEGRATION01/alerts" `
    -Method GET
```

## 11. Tests automatisés

Chaque microservice possède sa propre suite de tests.

### 11.1 Telemetry Service

Les tests couvrent notamment :

- La logique métier de réception et de sauvegarde des télémétries.
- La publication des événements Kafka.
- Le comportement du contrôleur REST.
- Les validations des requêtes.
- Les tests d'intégration.

Les principales classes de test sont :

- `TelemetryServiceTest`
- `TelemetryProducerTest`
- `TelemetryControllerTest`
- `TelemetryIntegrationTest`
- `TelemetryKafkaIntegrationTest`

La suite contient 11 tests confirmés.

### 11.2 Vehicle Analysis Service

Les tests couvrent notamment :

- Le calcul du Health Score.
- La détection des alertes.
- L'orchestration de l'analyse.
- La consommation des événements Kafka.
- La consultation des rapports et des alertes.
- Les tests d'intégration Kafka et REST.

Les principales classes de test sont :

- `HealthScoreCalculatorTest`
- `AlertDetectionServiceTest`
- `VehicleAnalysisServiceTest`
- `VehicleQueryServiceTest`
- `TelemetryConsumerTest`
- `VehicleQueryControllerTest`
- `VehicleAnalysisIntegrationTest`
- `VehicleQueryControllerIntegrationTest`
- `VehicleAnalysisServiceApplicationTests`

### 11.3 Exécuter les tests depuis IntelliJ

Pour chaque microservice :

1. Ouvrir le projet dans IntelliJ.
2. Ouvrir la fenêtre Gradle.
3. Développer `Tasks`.
4. Ouvrir `verification`.
5. Exécuter la tâche `test`.

### 11.4 Exécuter les tests depuis PowerShell

Dans le dossier de chaque microservice :

```powershell
.\gradlew clean test
```

La JVM utilisée par Gradle doit être configurée sur Java 21.

Les tests utilisent H2 pour isoler les données de test des bases PostgreSQL utilisées par l'application.

Les tests Kafka utilisent Embedded Kafka et Awaitility pour vérifier les traitements asynchrones.

## 12. Scénarios de test fonctionnels

Les scénarios suivants permettent de vérifier les principales fonctionnalités de la plateforme.

| Scénario | Résultat attendu |
|---|---|
| Réception d'une télémétrie valide | Données sauvegardées et événement Kafka publié |
| Réception d'une télémétrie invalide | Requête rejetée par les validations |
| Consommation d'un événement Kafka | Analyse du véhicule déclenchée |
| Kilométrage supérieur à 100 000 km | Pénalité appliquée au Health Score |
| Pression des pneus inférieure à 1.8 bar | Alerte HIGH |
| Batterie inférieure à 12 V | Alerte MEDIUM |
| Température moteur supérieure à 110 °C | Alerte HIGH |
| Niveau de carburant inférieur à 10 % | Alerte LOW |
| Présence d'un code erreur | Alerte HIGH |
| Rappel actif et critique | Pénalité de 20 points et alerte CRITICAL |
| Consultation d'un VIN analysé | Rapport de santé retourné |
| Consultation d'un VIN inexistant | HTTP 404 pour le rapport |

WireMock permet de tester différents comportements de l'API de rappels en configurant les réponses correspondant aux différents VIN.

## 13. Gestion des erreurs et points d'attention

Quelques vérifications sont utiles en cas de problème au démarrage ou pendant les tests.

### Docker ne démarre pas

Vérifier que Docker Desktop est lancé et que les conteneurs sont opérationnels :

```powershell
docker compose ps
```

### Kafka n'est pas accessible

Vérifier les logs :

```powershell
docker compose logs -f renault-kafka
```

Vérifier également que le topic `telemetry.received` existe.

### PostgreSQL n'est pas accessible

Vérifier les conteneurs et leurs logs :

```powershell
docker compose ps
docker compose logs -f telemetry-db
docker compose logs -f analysis-db
```

### WireMock n'est pas accessible

Vérifier les logs :

```powershell
docker compose logs -f wiremock
```

Vérifier que le service répond :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/health" `
    -Method GET
```

Consulter les mappings :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

Si les mappings nécessaires ne sont pas présents, les enregistrer avant de relancer le scénario de démonstration.

### Le microservice d'analyse ne reçoit pas les événements

Vérifier :

- Que Kafka est démarré.
- Que le topic `telemetry.received` existe.
- Que le producteur publie bien les événements.
- Que le consumer utilise le bon topic.
- Que le groupe `vehicle-analysis-group` est correctement configuré.
- Que les configurations de désérialisation correspondent au format de l'événement.

### Le rapport de santé retourne HTTP 404

Vérifier que :

- La télémétrie a bien été enregistrée.
- L'événement Kafka a été publié.
- Le consumer a bien traité l'événement.
- L'analyse a été enregistrée dans `analysis_db`.
- Le VIN utilisé dans la requête correspond au VIN analysé.

### L'appel à l'API de rappels échoue

Vérifier que WireMock est démarré et accessible à l'adresse configurée :

```properties
recall-api.base-url=http://localhost:8089
```

Vérifier également que le mapping correspondant au VIN demandé est enregistré et que sa réponse respecte le format attendu par `RecallCampaignResponse`.

## 14. Documentation détaillée des microservices

Chaque microservice possède son propre README avec des explications plus détaillées.

- [Telemetry Service](telemetry-service/README.md)
- [Vehicle Analysis Service](vehicle-analysis-service/README.md)

Ces documents présentent notamment l'architecture interne, les classes principales, les règles métier, les commandes de vérification, les scénarios de test et les explications techniques.

## 15. Conclusion

La Renault Vehicle Health Platform met en œuvre une architecture microservices orientée événements.

Le `telemetry-service` est responsable de la réception et de la publication des données de télémétrie.

Le `vehicle-analysis-service` traite ces événements, calcule le Health Score, détecte les alertes, prend en compte les campagnes de rappel et expose les résultats via des API REST.

L'utilisation de Spring Boot, PostgreSQL, Apache Kafka, WireMock, Docker et des tests automatisés permet de démontrer une architecture modulaire, indépendante et évolutive.