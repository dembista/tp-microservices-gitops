# Exécution & dépannage

## Prérequis
- Java 17+ (projet testé avec JDK 21)
- Ports libres : 8888, 8761, 8080/8088, 8081, 8082, 8083, 8084

## Ordre de démarrage
1. **config-server** (`:8888`) — doit être prêt avant les services qui importent la config.
2. **eureka-server** (`:8761`)
3. **produits-service** (`:8081`, puis optionnellement `:8083`)
4. **commandes-service** (`:8084`)
5. **meteo-service** (`:8082`)
6. **gateway** (`:8088`)

## Commandes individuelles

```powershell
cd C:\Users\lenov\tp-microservices\config-server; .\mvnw.cmd spring-boot:run
cd C:\Users\lenov\tp-microservices\eureka-server; .\mvnw.cmd spring-boot:run
cd C:\Users\lenov\tp-microservices\produits-service; .\mvnw.cmd spring-boot:run
cd C:\Users\lenov\tp-microservices\produits-service; .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"
cd C:\Users\lenov\tp-microservices\commandes-service; .\mvnw.cmd spring-boot:run
cd C:\Users\lenov\tp-microservices\meteo-service; .\mvnw.cmd spring-boot:run
cd C:\Users\lenov\tp-microservices\gateway; .\mvnw.cmd spring-boot:run
```

## Scénarios de test (TP)

### Produits
```powershell
Invoke-RestMethod http://localhost:8081/api/produits/mil      # 200, instance 8081
try { Invoke-RestMethod http://localhost:8081/api/produits/riz } catch { $_.Exception.Message } # 404
```

### Commande (RestTemplate + load balancing)
```powershell
Invoke-RestMethod -Uri http://localhost:8084/api/commandes -Method Post -ContentType "application/json" -Body '{"produit":"arachide","quantiteKg":100}'
# montantXof=50000, prixFourniPar alterne 8081/8083
```

### Basculer vers Feign
Dans `config-repo/commandes-service.yml` :
```yaml
commandes:
  client: feign
```
Redémarrer config-server puis commandes-service (ou POST `/actuator/refresh` sur commandes-service).

### Résilience
- Arrêter une instance produits : les commandes continuent (retry / load balancer).
- Arrêter les deux instances : après un prix connu, le fallback renvoie `prixFourniPar="secours"` ; sinon 503.
- Circuit breaker : `GET http://localhost:8084/actuator/circuitbreakers`.
- Produit inconnu : 400, ne déclenche pas le circuit.

## Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| `UnknownHostException: produits-service` | pas d'Eureka / pas `@LoadBalanced` | vérifier Eureka :8761, dépendance eureka-client, annotation `@LoadBalanced` |
| `No instances available` | service non inscrit | attendre l'enregistrement Eureka (~30s), vérifier `defaultZone` |
| 404 via gateway | route manquante / service down | vérifier `gateway` routes et Eureka |
| 405 sur `/api/commandes` | GET au lieu de POST | utiliser POST avec body JSON |
| 400 sur commande | body invalide ou produit inconnu | body: `{"produit":"arachide","quantiteKg":100}` ; produits valides: arachide, mil, oignon |
| `Failed to fetch` (Swagger) | appel direct CORS / mauvaise URL serveur | choisir serveur `Gateway (/)` ; Ctrl+F5 |
| Seulement "commandes" dans Swagger | cache navigateur / ancienne config gateway | Ctrl+F5 ou navigation privée ; vérifier `/v3/api-docs/swagger-config` |
| Port déjà utilisé | ancien process Java | `Get-NetTCPConnection -LocalPort <port> -State Listen` puis `Stop-Process -Id <pid> -Force` |
| Erreur compile BOM `\ufeff` | fichier Java encodé UTF-8 avec BOM | ré-enregistrer en UTF-8 sans BOM |
| H2 console refusée | frame/origin | `spring.h2.console.settings.web-allow-others: true` (déjà configuré) |
| Config non prise en compte | config-server pas redémarré / import absent | redémarrer config-server puis le service, ou `/actuator/refresh` |

## Arrêt

```powershell
# lister les ports
8888,8761,8081,8082,8083,8084,8088 | ForEach-Object { $p=$_; Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue | Select-Object LocalPort,OwningProcess }

# arrêter un PID
Stop-Process -Id <PID> -Force
```
