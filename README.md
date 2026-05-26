# CRM Fidélité Hydrocarbures

Système CRM de carte de fidélité pour stations-service, construit en microservices Spring Boot.

## Architecture

```
Client → API Gateway (8080) → [customer|card|points|reward]-service
                  ↑ JWT validation via Keycloak (8180)
                  ↓ Service discovery via Eureka (8761)
                  ↓ Config centralisée via Config Server (8888)
Kafka: points-earned, customer-created, reward-claimed
PostgreSQL: 1 schema par service (db_customer, db_card, db_points, db_reward)
```

## Démarrage rapide

### Prérequis
- Docker Desktop 24+
- Docker Compose v2+
- (Pour dev local) Java 21, Maven 3.9+

### Lancer tout en 1 commande

```bash
docker compose up -d
```

Attendre ~2 minutes que tous les services démarrent, puis vérifier:

```bash
docker compose ps
```

### URLs

| Service       | URL                                  |
|---------------|--------------------------------------|
| API Gateway   | http://localhost:8080                |
| Keycloak      | http://localhost:8180/admin          |
| Eureka        | http://localhost:8761                |
| Config Server | http://localhost:8888                |

### Credentials Keycloak (admin console)
- URL: http://localhost:8180/admin
- Login: `admin` / `admin123`
- Realm: `hydro-crm`

### Utilisateurs de test (realm hydro-crm)
| Utilisateur   | Mot de passe   | Rôle         |
|---------------|----------------|--------------|
| admin-crm     | Admin123!      | crm-admin    |
| agent-test    | Agent123!      | crm-agent    |
| station-test  | Station123!    | crm-station  |

## Obtenir un token JWT

```bash
curl -X POST http://localhost:8180/realms/hydro-crm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=crm-frontend&grant_type=password&username=agent-test&password=Agent123!"
```

## Exemples d'appels API

### Créer un client

```bash
TOKEN="<votre_jwt>"

curl -X POST http://localhost:8080/api/customers \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Youssef",
    "lastName": "Alaoui",
    "email": "youssef@example.ma",
    "phone": "+212661234567",
    "identityNumber": "BE123456",
    "cardTypeCode": "SILVER"
  }'
```

### Enregistrer un achat carburant

```bash
curl -X POST http://localhost:8080/api/points/fuel-purchase \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "HYD0000001234567",
    "customerId": "<customer_id>",
    "liters": 45.5,
    "amountMad": 682.50,
    "fuelType": "GASOIL",
    "stationCode": "CAS-001",
    "cardTypeCode": "SILVER"
  }'
```

### Consulter les récompenses disponibles

```bash
curl "http://localhost:8080/api/rewards/eligible?cardTypes=SILVER,GOLD&points=500" \
  -H "Authorization: Bearer $TOKEN"
```

## Structure du projet

```
crm-fidelite/
├── pom.xml                    # Parent POM Maven
├── docker-compose.yml         # Déploiement complet
├── docker/
│   ├── init-multiple-dbs.sh   # Init PostgreSQL multi-schemas
│   └── keycloak/
│       └── realm-hydro-crm.json
├── eureka-server/             # Registry Eureka :8761
├── config-server/             # Config centralisée :8888
├── api-gateway/               # Gateway + sécurité JWT :8080
├── customer-service/          # Clients + cartes fidélité :8081
├── card-service/              # Types cartes + avantages :8082
├── points-service/            # Points carburant :8083
└── reward-service/            # Récompenses :8084
```

## Types de cartes

| Code     | Points/litre | Remise pompe | Niveau requis |
|----------|-------------|--------------|---------------|
| SILVER   | 1 pt        | 0%           | Entrée        |
| GOLD     | 1.5 pts     | 2%           | 500 L/mois    |
| PLATINUM | 2 pts       | 5%           | 1000 L/mois   |

## Développement local (sans Docker)

1. Démarrer PostgreSQL, Kafka et Keycloak en Docker:
```bash
docker compose up -d postgres zookeeper kafka keycloak
```

2. Démarrer les services Spring dans l'ordre:
```bash
cd eureka-server && mvn spring-boot:run &
cd config-server && mvn spring-boot:run &
cd api-gateway && mvn spring-boot:run &
cd customer-service && mvn spring-boot:run
```

## Logs & monitoring

```bash
# Logs d'un service
docker compose logs -f customer-service

# Santé de tous les services
curl http://localhost:8080/actuator/health
```
