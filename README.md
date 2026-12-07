# E-Bank : Systèmes Distribués Agentiques (Examen ENSET)

**Auteur :** BEZZOUR Lina Malak (BDCC3)

Application bancaire en microservices qui gère des **bénéficiaires** et des **virements**, avec un **assistant IA** (chatbot) capable de consulter les données grâce au protocole **MCP**.

## Architecture

```
Frontend React (5173)
        |
   Gateway (9999)  <---->  Discovery / Eureka (8761)
        |                  Config Server (8888)
        +--> beneficiary-service (8081) --+
        +--> transfer-service    (8082) --+--> Axon Server (8024 / 8124)
        +--> chat-bot-service    (8083) --> serveurs MCP de beneficiary et transfer
```

| Module | Rôle | Port |
|---|---|---|
| `discovery-service` | Annuaire des services (Eureka) | 8761 |
| `config-service` | Configuration centralisée (Spring Cloud Config) | 8888 |
| `gateway-service` | Point d'entrée unique (Spring Cloud Gateway) | 9999 |
| `beneficiary-service` | Bénéficiaires : CQRS / Event Sourcing (Axon), validation du RIB, serveur MCP | 8081 |
| `transfer-service` | Virements : montant > 100 DH, vérification du solde, transitions d'état, serveur MCP | 8082 |
| `chat-bot-service` | Assistant IA (Spring AI + OpenAI) qui utilise les outils MCP | 8083 |
| `frontend` | Interface web React (Vite) | 5173 |

## Technologies

Java 21, Spring Boot 3.5, Spring Cloud 2025.0, Axon Framework 4.13, Spring AI 1.1 (MCP), H2, React 18 + Vite, Docker.

## Lancement en local

1. Axon Server :
   ```bash
   docker run -d --name exam-axonserver -p 8024:8024 -p 8124:8124 axoniq/axonserver
   ```
2. Construire le projet :
   ```bash
   mvn clean package -DskipTests
   ```
3. Démarrer les services dans cet ordre : discovery, config, beneficiary, transfer, chat-bot, gateway.
   Le chatbot a besoin de la variable d'environnement `OPENAI_API_KEY` (la clé n'est jamais écrite dans le code).
4. Frontend :
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Puis ouvrir http://localhost:5173

## Principaux endpoints (via la gateway)

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/beneficiaries` | Créer un bénéficiaire |
| GET | `/queries/beneficiaries` | Lister les bénéficiaires |
| POST | `/commands/transfers` | Créer un virement |
| PUT | `/commands/transfers/{id}/status/{status}` | Changer l'état d'un virement |
| GET | `/queries/transfers` | Lister les virements |
| GET | `/chat?query=...` | Poser une question à l'assistant |

## Rapport

Les captures d'écran de chaque question se trouvent dans `rapport/captures/`.
