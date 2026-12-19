# API Gateway (Spring Cloud Gateway)

## Rôle
Point d'entrée unique du client. Route les requêtes vers les services via Eureka (`lb://...`) et agrège la documentation OpenAPI.

## Configuration
- Port : `8088`
- Fichier : `gateway/src/main/resources/application.yml` (routes) + `config-repo/gateway.yml` (port/logging/swagger).

## Routes

| Id | Prédicat | Cible |
|---|---|---|
| `produits` | `/api/produits/**` | `lb://produits-service` |
| `commandes` | `/api/commandes/**` | `lb://commandes-service` |
| `meteo` | `/api/meteo/**` | `lb://meteo-service` |
| `produits-docs` | `/produits-service/v3/api-docs` | `lb://produits-service` (RewritePath) |
| `commandes-docs` | `/commandes-service/v3/api-docs` | `lb://commandes-service` (RewritePath) |
| `meteo-docs` | `/meteo-service/v3/api-docs` | `lb://meteo-service` (RewritePath) |
| `produits-h2` | `/produits-service/h2-console/**` | `lb://produits-service` (RewritePath) |
| `commandes-h2` | `/commandes-service/h2-console/**` | `lb://commandes-service` (RewritePath) |

Le filtre `RewritePath` retire le préfixe de service avant de forwarder (`/produits-service/v3/api-docs` -> `/v3/api-docs`).

## Swagger agrégé

- UI : http://localhost:8088/swagger-ui.html
- La liste déroulante "Select a definition" propose : `produits-service`, `commandes-service`, `meteo-service`.
- Le dropdown "Servers" dans chaque spec permet de cibler la Gateway (`/`) ou une instance directe.

Config (`config-repo/gateway.yml` / `application.yml`) :
```yaml
springdoc:
  swagger-ui:
    path: /swagger-ui.html
    urls:
      - name: produits-service
        url: /produits-service/v3/api-docs
      - name: commandes-service
        url: /commandes-service/v3/api-docs
      - name: meteo-service
        url: /meteo-service/v3/api-docs
```

## Dépannage
- Si seul "commandes" apparaît : cache navigateur -> Ctrl+F5 ou navigation privée.
- 503 via gateway : service cible non démarré / pas encore inscrit dans Eureka.
- 405 sur `/api/commandes` : méthode GET utilisée alors que l'endpoint de création est en POST.
