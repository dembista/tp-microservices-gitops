# commandes-service

Service de prise de commande. Il récupère le prix du produit auprès de `produits-service` (via Eureka), calcule le montant, puis persiste la commande en H2.

## Port
- 8084

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| POST | `/api/commandes` | Passe une commande |
| GET | `/api/commandes` | Liste les commandes enregistrées |

### Passer une commande

Body :
```json
{"produit":"arachide","quantiteKg":100}
```

```powershell
Invoke-RestMethod -Uri http://localhost:8088/api/commandes -Method Post -ContentType "application/json" -Body '{"produit":"arachide","quantiteKg":100}'
```

Réponse :
```json
{"produit":"arachide","quantiteKg":100,"prixKgXof":500,"montantXof":50000,"prixFourniPar":"8081"}
```

`prixFourniPar` indique l'instance produits qui a répondu (8081/8083) ou `secours` (fallback).

### Erreurs
- Produit inconnu : `400 Bad Request` avec message `Produit inconnu : ...`
- Catalogue indisponible sans prix connu : `503 Service Unavailable`
- Body absent/malformé : `400`

## Architecture interne (hexagonale légère)

- `CatalogueProduits` (port) : `ProduitDetail trouver(String nom)`
- Adaptateurs :
  - `CatalogueRestTemplate` (`@ConditionalOnProperty commandes.client=resttemplate`)
  - `CatalogueFeign` (`@ConditionalOnProperty commandes.client=feign`)
- `CatalogueResilient` : décorateur Resilience4j (`@Retry` + `@CircuitBreaker`) autour du port, avec cache du dernier prix connu et fallback.
- `CommandeController` : utilise `CatalogueResilient`, persiste en H2.

Le contrôleur ne dépend pas du client HTTP : on bascule d'implémentation par config.

## RestTemplate vs Feign

| | RestTemplate | Feign |
|---|---|---|
| Activation | `commandes.client=resttemplate` | `commandes.client=feign` |
| Appel | `restTemplate.getForObject("http://produits-service/...", ...)` | interface `@FeignClient(name="produits-service")` |
| Load balancing | `@LoadBalanced` sur le bean `RestTemplate` | automatique (Eureka) |
| Timeouts | `RestTemplateBuilder.connectTimeout/readTimeout` | `spring.cloud.openfeign.client.config.*` |
| Erreurs | `HttpClientErrorException.NotFound`, `ResourceAccessException` | `FeignException.NotFound`, `RetryableException` |

Basculer :
```yaml
commandes:
  client: feign
```
(puis restart / refresh selon le cas).

## Résilience (Resilience4j)

Configuration (`config-repo/commandes-service.yml`, instance `produits`) :
- Circuit breaker : fenêtre 5 appels, 50% d'échecs -> OPEN, 10s en OPEN, 2 appels en HALF_OPEN.
- Retry : 3 tentatives max, 500ms entre tentatives.
- `ignore-exceptions` : `ProduitInconnuException` (erreur métier, pas une panne), `CallNotPermittedException` (circuit ouvert).

Fallback (`CatalogueResilient.secours`) :
- `ProduitInconnuException` -> relancée (400 conservé).
- Autre panne -> renvoie le dernier prix connu (`prixFourniPar = "secours"`), sinon 503.

Actuator :
```powershell
Invoke-RestMethod http://localhost:8084/actuator/circuitbreakers
Invoke-RestMethod http://localhost:8084/actuator/retries
```

## H2
- JDBC : `jdbc:h2:mem:commandesdb`
- User : `sa` / mot de passe : (vide)
- Console : http://localhost:8084/h2-console (ou `/commandes-service/h2-console` via gateway)

## Code (principaux fichiers)
- `CommandeController` : POST/GET commandes
- `CatalogueProduits`, `CatalogueRestTemplate`, `ProduitsFeignClient`, `CatalogueFeign`
- `CatalogueResilient` : retry/circuit breaker/fallback
- `CommandeEntity` / `CommandeRepository` : persistance H2
- `RestTemplateConfig` : bean RestTemplate load-balanced + timeouts
