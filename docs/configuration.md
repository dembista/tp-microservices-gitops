# Configuration centralisée

## Principe

`config-server` expose les fichiers de configuration du dossier `config-repo/`. Chaque service les importe au démarrage via :

```yaml
spring:
  config:
    import: optional:configserver:http://localhost:8888
```

`optional:` permet au service de démarrer même si le config-server est indisponible (il utilisera alors ses valeurs locales / valeurs par défaut).

## config-server

- Port : `8888`
- Profil : `native` (lecture de fichiers locaux, pas de Git)
- Emplacement : `file:./../config-repo` (relatif au répertoire de lancement du config-server)

`config-server/src/main/resources/application.yml` :
```yaml
server:
  port: 8888
spring:
  application:
    name: config-server
  profiles:
    active: native
  cloud:
    config:
      server:
        native:
          search-locations: file:./../config-repo
```

## Fichiers de config (`config-repo/`)

| Fichier | Cible |
|---|---|
| `produits-service.yml` | `spring.application.name=produits-service` |
| `commandes-service.yml` | `commandes-service` |
| `gateway.yml` | `gateway` |
| `meteo-service.yml` | `meteo-service` |

### `produits-service.yml` (extrait)
- `message.bienvenue` : message exposé par `/api/produits/config`
- datasource H2 `jdbc:h2:mem:produitsdb`, console `/h2-console`
- `server.error.include-message: always`

### `commandes-service.yml` (extrait)
- `server.port: 8084`
- `commandes.client: resttemplate` (ou `feign`) — sélection de l'adaptateur HTTP
- datasource H2 `jdbc:h2:mem:commandesdb`, console `/h2-console`
- timeouts Feign (`spring.cloud.openfeign.client.config.produits-service`)
- Resilience4j (circuit breaker + retry sur l'instance `produits`)
- Actuator : `health,refresh,circuitbreakers,retries`

### `gateway.yml`
- `server.port: 8088`
- configuration `springdoc.swagger-ui.urls` pour agréger les 3 specs

> Note : les routes gateway sont actuellement définies dans `gateway/src/main/resources/application.yml` (local). `config-repo/gateway.yml` porte le port/logging/swagger-ui.

## Rafraîchir une config sans redémarrer

Le endpoint Actuator `refresh` est exposé (commandes-service) :
```powershell
Invoke-WebRequest -Uri http://localhost:8084/actuator/refresh -Method Post -ContentType "application/json" -Body '{}'
```
Nécessite que le bean soit `@RefreshScope` pour être rechargé ; les propriétés lues directement (ex. `@Value` sans refresh scope) demandent un redémarrage selon le cas.
