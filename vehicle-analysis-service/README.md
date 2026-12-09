# Renault Vehicle Health Platform — Vehicle Analysis Service

## 1. Présentation

Le `vehicle-analysis-service` est responsable de l'analyse de l'état de santé des véhicules.

Il consomme les événements Kafka publiés par `telemetry-service`, applique les règles métier pour calculer un Health Score, détecte les alertes et sauvegarde les résultats dans PostgreSQL.

Il expose également des API REST permettant de consulter le dernier rapport de santé et les alertes d'un véhicule.

## 2. Architecture

### Responsabilités

- Consommer les événements Kafka.
- Récupérer les campagnes de rappel (recalls) depuis un service externe.
- Calculer le Health Score du véhicule.
- Détecter les anomalies et générer des alertes.
- Persister les analyses et alertes.
- Exposer les API REST de consultation.

### Flux fonctionnel

```text
                 Kafka
            telemetry.received
                    |
                    v
             TelemetryConsumer
                    |
                    v
          VehicleAnalysisService
                    |
          +---------+----------+
          |                    |
          v                    v
 HealthScoreCalculator   RecallCampaignClient
          |                    |
          |              External Recall API
          |                    |
          +---------+----------+
                    |
                    v
           AlertDetectionService
                    |
             +------+------+
             |             |
             v             v
       VehicleAnalysis  VehicleAlert
             |             |
             +------+------+
                    |
                    v
                PostgreSQL
                    |
                    v
             VehicleQueryService
                    |
                    v
           VehicleQueryController
                    |
                    v
               REST API
```

### Organisation du code

```text
vehicle-analysis-service/
├── src/
│   ├── main/
│   │   ├── java/com/renault/vehicleanalysis/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── event/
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
| Spring Boot 4.2.0 | Framework |
| Spring WebMVC | API REST |
| Spring Data JPA | Persistance |
| Hibernate | ORM |
| PostgreSQL 16 | Base de données |
| Apache Kafka 4.1.0 | Consommation d'événements |
| Spring Kafka | Consumer Kafka |
| Spring RestClient | Appel du service externe |
| Lombok | Réduction du code répétitif |
| Springdoc OpenAPI | Documentation API |
| JUnit 5 | Tests |
| Mockito | Tests unitaires |
| MockMvc | Tests REST |
| Embedded Kafka | Tests Kafka |
| H2 | Base de données de test |
| Awaitility | Attente asynchrone dans les tests |
| WireMock | Simulation de l'API externe de campagnes de rappel |

## 4. Prérequis

Avant de démarrer le microservice, les outils suivants doivent être installés :

- Java JDK 21.
- Docker Desktop.
- Docker Compose.
- IntelliJ IDEA ou un IDE compatible Gradle.

Les composants d'infrastructure suivants doivent être disponibles pour exécuter le scénario fonctionnel complet :

- PostgreSQL : stockage des analyses et des alertes.
- Apache Kafka : réception des événements de télémétrie.
- WireMock : simulation de l'API externe de campagnes de rappel.

Vérifier les installations :

```powershell
java -version
docker --version
docker compose version
```

Dans IntelliJ, vérifier que Gradle utilise Java 21 :

`Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM`

## 5. Infrastructure Docker

L'infrastructure est partagée avec `telemetry-service`.

Elle comprend les deux bases PostgreSQL, Apache Kafka et WireMock.

### Démarrer l'infrastructure

Depuis la racine du projet :

```powershell
cd infrastructure
docker compose up -d
```

Vérifier les conteneurs :

```powershell
docker compose ps
```

Services utilisés :

| Service | Port |
|---|---:|
| telemetry-db | 5433 |
| analysis-db | 5434 |
| renault-kafka | 9092 |
| WireMock | 8089 |

### Vérifier WireMock

WireMock simule l'API externe de campagnes de rappel utilisée par `RecallCampaignClient`.

Vérifier que WireMock est accessible :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

Cette commande retourne les mappings enregistrés dans WireMock.

Chaque mapping définit une requête HTTP à reconnaître et la réponse simulée à retourner.

Pour tester directement l'API simulée :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/api/v1/recalls/VF1INTEGRATION01" `
    -Method GET
```

Cette requête suppose qu'un mapping correspondant à ce VIN a été configuré.

Les mappings nécessaires doivent être chargés avant d'exécuter les scénarios fonctionnels qui utilisent l'API de rappels.

### Consulter les logs

```powershell
docker compose logs -f analysis-db
docker compose logs -f renault-kafka
docker compose logs -f wiremock
```

### Arrêter l'infrastructure

```powershell
docker compose down
```

Pour supprimer également les volumes :

```powershell
docker compose down -v
```

Attention : cette dernière commande supprime les données persistées.

## 6. Configuration PostgreSQL

Le service utilise une base indépendante :

```text
analysis_db
```

| Paramètre | Valeur |
|---|---|
| Host | localhost |
| Port | 5434 |
| Database | analysis_db |
| Username | renault |
| Password | renault123 |

### Connexion à la base

```powershell
docker exec -it analysis-db psql -U renault -d analysis_db
```

### Vérifier les tables

```sql
\dt
```

Les entités principales sont :

- `vehicle_analysis`
- `vehicle_alert`

Les noms physiques peuvent dépendre de la stratégie de nommage Hibernate configurée.

### Vérifier la structure

```sql
\d vehicle_analysis
\d vehicle_alert
```

### Consulter les analyses

```sql
SELECT * FROM vehicle_analysis;
```

### Consulter les alertes

```sql
SELECT * FROM vehicle_alert;
```

### Consulter la dernière analyse par VIN

```sql
SELECT *
FROM vehicle_analysis
WHERE vin = 'VF1INTEGRATION01'
ORDER BY analysis_date DESC
LIMIT 1;
```

### Consulter les alertes d'un véhicule

```sql
SELECT *
FROM vehicle_alert
WHERE vin = 'VF1INTEGRATION01'
ORDER BY detected_at DESC;
```

### Vérifier le nombre d'analyses

```sql
SELECT COUNT(*) FROM vehicle_analysis;
```

### Vérifier le nombre d'alertes

```sql
SELECT COUNT(*) FROM vehicle_alert;
```

Quitter PostgreSQL :

```sql
\q
```

## 7. Configuration Kafka

Le service consomme le topic :

```text
telemetry.received
```

Le groupe de consommateurs est :

```text
vehicle-analysis-group
```

Le consumer utilise le VIN comme clé métier de l'événement.

### Vérifier le topic

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
```

### Décrire le topic

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic telemetry.received
```

### Vérifier les groupes de consommateurs

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --list
```

### Vérifier le groupe du service d'analyse

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group vehicle-analysis-group
```

Cette commande permet notamment d'observer les offsets et le lag du consumer.

### Lire les événements Kafka

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic telemetry.received --from-beginning --property print.key=true
```

## 8. Calcul du Health Score

Le Health Score représente un indicateur synthétique de l'état de santé du véhicule.

Le score initial est de 100 points.

Les règles métier implémentées sont les suivantes :

| Condition | Pénalité |
|---|---:|
| Mileage > 100 000 km | -10 |
| Mileage > 200 000 km | -20 |
| Tire pressure < 1.8 bar | -10 |
| Battery voltage < 12 V | -15 |
| Engine temperature > 110 °C | -20 |
| Fuel level < 10 % | -5 |
| Chaque error code | -5 |
| Campagne de rappel active et critique | -20 |

La pénalité de kilométrage est appliquée avec une condition `if / else if` afin de ne pas cumuler les deux pénalités.

Le résultat final est limité entre 0 et 100.

### Exemple de calcul

Données reçues :

```json
{
  "vin": "VF1INTEGRATION01",
  "mileage": 150000,
  "tirePressure": 1.5,
  "batteryVoltage": 13.0,
  "engineTemperature": 90.0,
  "fuelLevel": 50,
  "errorCodes": ["P0300"]
}
```

Calcul :

| Élément | Score |
|---|---:|
| Score initial | 100 |
| Mileage > 100 000 km | -10 |
| Tire pressure < 1.8 bar | -10 |
| Un code erreur | -5 |
| Total | 75 |

Health Score final :

```text
75 / 100
```

La campagne de rappel critique, si elle est active, entraîne une pénalité supplémentaire de 20 points.

## 9. Détection des alertes

Le service génère des alertes selon les anomalies détectées.

| Type d'alerte | Condition | Sévérité |
|---|---|---|
| LOW_TIRE_PRESSURE | Tire pressure < 1.8 | HIGH |
| LOW_BATTERY | Battery voltage < 12 | MEDIUM |
| HIGH_ENGINE_TEMPERATURE | Engine temperature > 110 | HIGH |
| LOW_FUEL | Fuel level < 10 | LOW |
| ERROR_CODE | Présence d'un code erreur | HIGH |
| RECALL_CAMPAIGN | Rappel actif et critique | CRITICAL |

Chaque alerte contient notamment :

- VIN.
- Type d'alerte.
- Sévérité.
- Description.
- Date de détection.

Les alertes sont enregistrées dans `vehicle_alert`.

## 10. Intégration avec le service externe de rappels

Le `RecallCampaignClient` utilise Spring `RestClient` pour communiquer avec une API externe de campagnes de rappel.

Dans le cadre de ce projet, cette API externe est simulée avec **WireMock**.

### Configuration

Dans `application.properties` :

```properties
recall-api.base-url=http://localhost:8089
```

L'endpoint appelé est :

```http
GET /api/v1/recalls/{vin}
```

Exemple :

```http
GET http://localhost:8089/api/v1/recalls/VF1INTEGRATION01
```

### Rôle de WireMock

WireMock permet de simuler les réponses de l'API externe sans dépendre d'un véritable fournisseur de données.

Les mappings peuvent représenter différents scénarios :

- Un véhicule avec une campagne de rappel active et critique.
- Un véhicule avec une campagne active de faible sévérité.
- Un véhicule sans campagne de rappel.

Le `vehicle-analysis-service` utilise la réponse obtenue pour :

- Adapter le Health Score lorsqu'une campagne critique est active.
- Générer une alerte de type `RECALL_CAMPAIGN` avec une sévérité `CRITICAL`.

### Vérifier les mappings

Avant de lancer un scénario fonctionnel, vérifier les mappings enregistrés :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

### Tester directement l'API simulée

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/api/v1/recalls/VF1INTEGRATION01" `
    -Method GET
```

La réponse doit respecter le format attendu par `RecallCampaignResponse`.

### WireMock et les tests automatisés

Les tests automatisés actuels utilisent un mock de `RecallCampaignClient` pour isoler la logique métier et ne pas dépendre d'un service externe.

WireMock est utilisé pour les scénarios fonctionnels nécessitant de tester la communication réelle entre `RecallCampaignClient` et une API HTTP simulée.

Il faut donc distinguer les tests unitaires et d'intégration automatisés de la démonstration fonctionnelle utilisant l'infrastructure Docker.

## 11. Démarrer le microservice

Depuis le dossier `vehicle-analysis-service` :

```powershell
.\gradlew bootRun
```

Le service démarre sur :

```text
http://localhost:8082
```

### Swagger UI

```text
http://localhost:8082/swagger-ui/index.html
```

## 12. API REST

Le `vehicle-analysis-service` expose deux endpoints REST permettant de consulter les résultats d'analyse des véhicules.

Ces endpoints peuvent être testés de deux manières :
- Avec Swagger UI, directement depuis le navigateur.
- Avec PowerShell, en envoyant des requêtes HTTP.

### 12.1 Documentation interactive avec Swagger UI

L'application intègre Swagger UI pour explorer et tester les endpoints REST.

Démarrer `vehicle-analysis-service`, puis ouvrir :

http://localhost:8082/swagger-ui/index.html

Swagger affiche les endpoints disponibles et permet d'exécuter les requêtes directement depuis l'interface.

### 12.2 Récupérer le rapport de santé

**Endpoint**

```http
GET /api/v1/vehicles/{vin}/health-report
```

**Avec Swagger UI**

1. Ouvrir Swagger UI.
2. Rechercher `GET /api/v1/vehicles/{vin}/health-report`.
3. Cliquer sur **Try it out**.
4. Renseigner le VIN :

```text
VF1INTEGRATION01
```

5. Cliquer sur **Execute**.

Swagger affiche le rapport de santé retourné par le service.

**Avec PowerShell**

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/vehicles/VF1INTEGRATION01/health-report" `
    -Method GET
```

Cette API retourne le dernier rapport d'analyse disponible pour le VIN demandé.

Le rapport contient notamment :

- VIN.
- Health Score.
- Mileage.
- Date de l'analyse.

Si aucune analyse n'existe pour le VIN demandé, le service retourne HTTP 404 Not Found.

### 12.3 Récupérer les alertes d'un véhicule

**Endpoint**

```http
GET /api/v1/vehicles/{vin}/alerts
```

**Avec Swagger UI**

1. Rechercher `GET /api/v1/vehicles/{vin}/alerts`.
2. Cliquer sur **Try it out**.
3. Renseigner le VIN :

```text
VF1INTEGRATION01
```

4. Cliquer sur **Execute**.

Swagger affiche la liste des alertes associées au véhicule.

**Avec PowerShell**

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/vehicles/VF1INTEGRATION01/alerts" `
    -Method GET
```

Cette API retourne la liste des alertes associées au véhicule, triées de la plus récente à la plus ancienne.

### 12.4 Scénarios de vérification

Les scénarios suivants peuvent être exécutés avec Swagger UI ou PowerShell.

| Scénario | Résultat attendu |
|---|---|
| Consulter le rapport d'un VIN analysé | HTTP 200 avec le rapport |
| Consulter les alertes d'un véhicule | HTTP 200 avec la liste des alertes |
| Consulter le rapport d'un VIN inexistant | HTTP 404 Not Found |

Ces tests permettent de vérifier le comportement des API après le traitement des événements Kafka par le microservice d'analyse.

## 13. Scénario complet de démonstration

Ce scénario permet de démontrer le fonctionnement des deux microservices.

### Étape 1 — Démarrer l'infrastructure

```powershell
cd infrastructure
docker compose up -d
docker compose ps
```

Vérifier que PostgreSQL, Kafka et WireMock sont démarrés.

### Étape 2 — Vérifier WireMock

Consulter les mappings :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

Vérifier qu'un mapping correspondant au VIN utilisé dans le scénario est présent.

Tester la réponse de l'API simulée :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/api/v1/recalls/VF1INTEGRATION01" `
    -Method GET
```

La réponse doit contenir les campagnes de rappel configurées pour ce véhicule.

Si les mappings ne sont pas présents, il faut les enregistrer avant de continuer.

### Étape 3 — Démarrer telemetry-service

Dans un terminal :

```powershell
cd telemetry-service
.\gradlew bootRun
```

### Étape 4 — Démarrer vehicle-analysis-service

Dans un autre terminal :

```powershell
cd vehicle-analysis-service
.\gradlew bootRun
```

Les étapes suivantes restent identiques : observer Kafka, envoyer une télémétrie, vérifier le traitement, consulter PostgreSQL et interroger les API REST.

### Étape 5 — Observer Kafka

Dans un troisième terminal :

```powershell
docker exec -it renault-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic telemetry.received --from-beginning --property print.key=true
```

### Étape 6 — Envoyer une télémétrie

Utiliser l'endpoint :

```http
POST http://localhost:8081/api/v1/telemetry
```

Avec un exemple de télémétrie valide.

### Étape 7 — Vérifier le consumer

Dans les logs de `vehicle-analysis-service`, vérifier les messages :

```text
========== TELEMETRY RECEIVED ==========
VIN: VF1INTEGRATION01
========== ANALYSIS COMPLETED ==========
VIN: VF1INTEGRATION01
Health Score: 75
========================================
```

### Étape 8 — Vérifier la base de données

```sql
SELECT * FROM vehicle_analysis;
SELECT * FROM vehicle_alert;
```

### Étape 9 — Consulter le rapport de santé

Le rapport peut être consulté depuis Swagger UI ou PowerShell.

**Avec Swagger UI :**

1. Ouvrir http://localhost:8082/swagger-ui/index.html.
2. Sélectionner `GET /api/v1/vehicles/{vin}/health-report`.
3. Cliquer sur **Try it out**.
4. Renseigner le VIN `VF1INTEGRATION01`.
5. Cliquer sur **Execute**.

**Avec PowerShell :**

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/vehicles/VF1INTEGRATION01/health-report" `
    -Method GET
```

Le rapport retourné doit notamment contenir le VIN, le Health Score et le kilométrage du véhicule.

### Étape 10 — Consulter les alertes

Les alertes peuvent également être consultées depuis Swagger UI ou PowerShell.

**Avec Swagger UI :**

1. Sélectionner `GET /api/v1/vehicles/{vin}/alerts`.
2. Cliquer sur **Try it out**.
3. Renseigner le VIN `VF1INTEGRATION01`.
4. Cliquer sur **Execute**.

**Avec PowerShell :**

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/vehicles/VF1INTEGRATION01/alerts" `
    -Method GET
```

La réponse contient les alertes détectées pour le véhicule, avec leur type, leur sévérité et leur description.
## 14. Tests automatisés

La suite de tests couvre les principales responsabilités du microservice, depuis le calcul du Health Score jusqu'à la consommation des événements Kafka et l'exposition des API REST.

### Tests unitaires

| Classe | Objectif |
|---|---|
| HealthScoreCalculatorTest | Vérifier les règles de calcul du score |
| AlertDetectionServiceTest | Vérifier les règles de détection des alertes |
| VehicleAnalysisServiceTest | Vérifier l'orchestration de l'analyse |
| VehicleQueryServiceTest | Vérifier les consultations |
| TelemetryConsumerTest | Vérifier le traitement des événements Kafka |
| VehicleQueryControllerTest | Vérifier les endpoints REST |

### Tests d'intégration

| Classe | Objectif |
|---|---|
| VehicleAnalysisIntegrationTest | Tester Kafka jusqu'à la persistance de l'analyse et des alertes |
| VehicleQueryControllerIntegrationTest | Tester les API REST avec la base H2 |
| VehicleAnalysisServiceApplicationTests | Vérifier le chargement du contexte Spring |

### Lancer les tests

Depuis IntelliJ :

`Gradle → Tasks → verification → test`

Ou depuis PowerShell :

```powershell
.\gradlew test
```

Les tests utilisent H2 afin d'isoler les données de test de PostgreSQL.

Le test Kafka utilise Embedded Kafka et Awaitility pour attendre le traitement asynchrone.

### Scénario de test Kafka de bout en bout

Le test `VehicleAnalysisIntegrationTest` vérifie :

1. La publication d'un événement sur `telemetry.received`.
2. La consommation par `TelemetryConsumer`.
3. L'appel du service d'analyse.
4. Le calcul du score.
5. La détection des alertes.
6. La persistance dans les repositories.
7. La vérification des données enregistrées.

Le scénario de test utilise un VIN dédié et un mock de `RecallCampaignClient`.

Résultat attendu pour le jeu de données de test :

- Health Score : 75.
- Mileage : 150000.
- Nombre d'alertes : 2.

### Scénario de test REST

Les tests REST vérifient :

- Le retour HTTP 200 pour un rapport existant.
- La présence des informations du rapport.
- Le retour HTTP 200 pour la liste des alertes.
- Le retour HTTP 404 pour un VIN inexistant.

### Intégration avec WireMock

WireMock est utilisé pour simuler l'API externe de campagnes de rappel appelée par `RecallCampaignClient`.

Il permet de tester le comportement du microservice face à différentes réponses de l'API externe, notamment :

- Un véhicule avec une campagne de rappel active et critique.
- Un véhicule avec une campagne active de faible sévérité.
- Un véhicule sans campagne de rappel.

Dans le projet, WireMock est accessible à l'adresse :

```text
http://localhost:8089
```

L'endpoint simulé est :

```http
GET /api/v1/recalls/{vin}
```

Avant de lancer un scénario fonctionnel utilisant WireMock, il faut :

1. Démarrer l'infrastructure Docker Compose.
2. Vérifier que WireMock est accessible.
3. Vérifier que les mappings nécessaires sont enregistrés.
4. Démarrer `vehicle-analysis-service`.
5. Envoyer une télémétrie correspondant au VIN configuré dans le mapping.

Vérifier les mappings avec PowerShell :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/__admin/mappings" `
    -Method GET
```

Tester directement une réponse simulée :

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8089/api/v1/recalls/VF1INTEGRATION01" `
    -Method GET
```

### Différence entre les tests automatisés et les tests fonctionnels

Les tests automatisés actuels utilisent un mock de `RecallCampaignClient` pour isoler la logique métier et éviter de dépendre d'un service externe.

WireMock intervient dans les scénarios fonctionnels pour vérifier la communication HTTP avec une API externe simulée.

## 15. Résumé

Le `vehicle-analysis-service` constitue le moteur métier de la plateforme.

Il consomme les événements de télémétrie, calcule un score de santé, détecte les anomalies, prend en compte les rappels critiques et expose les résultats via des API REST.

Il complète le `telemetry-service` dans une architecture distribuée et événementielle.
