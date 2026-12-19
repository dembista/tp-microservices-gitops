# TP Microservices — SunuAgri

Documentation du projet de TP (Spring Boot / Spring Cloud) : configuration centralisée, découverte de services, API Gateway, communication inter-services (RestTemplate/Feign) et résilience (Resilience4j).

## Vue d'ensemble

Le système simule une petite plateforme agricole :
- **produits-service** expose un catalogue de produits (prix au kg) stocké en H2.
- **commandes-service** passe des commandes en récupérant le prix auprès de `produits-service` (par le nom de service Eureka), puis persiste la commande en H2.
- **meteo-service** expose une météo simple.
- **gateway** est l'unique point d'entrée client (routage + Swagger agrégé).
- **eureka-server** assure la découverte de services.
- **config-server** centralise la configuration (profil `native`, dossier `config-repo/`).

## Architecture

```
[Client / Swagger]
        |
        v
  +-----------+        +---------------+        +--------------------+
  |  Gateway  |------->| Eureka Server |<-------|  config-server     |
  |  :8088    |  lb:// |    :8761      |        |  :8888 (native)    |
  +-----------+        +---------------+        +--------------------+
     |   |   \                 ^   ^   ^                 |
     |   |    \                |   |   |           lit config-repo/
     |   |     \               |   |   |
     v   v      v              |   |   |
 produits  commandes  meteo    |   |   |
 :8081/83   :8084     :8082----+   |   |
    ^          |                   |   |
    |          +--- lb://produits-service (RestTemplate ou Feign) 
    +------------------------------+
```

## Modules

| Module | Port | Rôle | Doc |
|---|---:|---|---|
| `config-server` | 8888 | Serveur de configuration centralisée (native) | [docs/config-server.md](config-server.md) |
| `eureka-server` | 8761 | Registre de découverte | [docs/eureka.md](eureka.md) |
| `gateway` | 8088 | Point d'entrée, routage `lb://`, Swagger agrégé | [docs/gateway.md](gateway.md) |
| `produits-service` | 8081, 8083 | Catalogue produits (H2) | [docs/produits-service.md](produits-service.md) |
| `commandes-service` | 8084 | Commandes, appel inter-service, résilience (H2) | [docs/commandes-service.md](commandes-service.md) |
| `meteo-service` | 8082 | Météo | [docs/meteo-service.md](meteo-service.md) |
| `config-repo/` | - | Fichiers de config servis par le config-server | [docs/configuration.md](configuration.md) |

## Démarrage rapide

### Prérequis
- Java 17 (vu : JDK 21 Eclipse Adoptium)
- Maven wrapper inclus (`mvnw.cmd`) dans chaque service

### Ordre de démarrage
1. `config-server` (8888)
2. `eureka-server` (8761)
3. `produits-service` (8081) et éventuellement une 2e instance (8083)
4. `commandes-service` (8084)
5. `meteo-service` (8082)
6. `gateway` (8088)

### Commande PowerShell (tout lancer)

```powershell
$base="C:\Users\lenov\tp-microservices"; New-Item -ItemType Directory -Force "$base\logs"|Out-Null; function S($n,$d,$a=""){ $p=Start-Process cmd.exe -ArgumentList "/c",".\mvnw.cmd spring-boot:run $a 1>>`"$base\logs\$n.out.log`" 2>>`"$base\logs\$n.err.log`"" -WorkingDirectory $d -PassThru -WindowStyle Hidden; Write-Host "$n -> PID $($p.Id)" }; S config-server "$base\config-server"; Start-Sleep 20; S eureka-server "$base\eureka-server"; Start-Sleep 20; S produits-8081 "$base\produits-service"; S produits-8083 "$base\produits-service" "-Dspring-boot.run.arguments=--server.port=8083"; S commandes-service "$base\commandes-service"; S meteo-service "$base\meteo-service"; S gateway "$base\gateway"
```

Logs : `tp-microservices/logs/*.out.log` / `*.err.log`.

### Lancer un seul service

```powershell
cd C:\Users\lenov\tp-microservices\produits-service
.\mvnw.cmd spring-boot:run
```

Instance produits sur un autre port :
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"
```

## URLs utiles

- Eureka : http://localhost:8761
- Swagger (agrégé, gateway) : http://localhost:8088/swagger-ui.html
- Swagger produits (direct) : http://localhost:8081/swagger-ui.html
- Swagger commandes (direct) : http://localhost:8084/swagger-ui.html
- Swagger meteo (direct) : http://localhost:8082/swagger-ui.html
- H2 produits : http://localhost:8081/h2-console (JDBC `jdbc:h2:mem:produitsdb`, user `sa`, mdp vide)
- H2 commandes : http://localhost:8084/h2-console (JDBC `jdbc:h2:mem:commandesdb`, user `sa`, mdp vide)

## Vérification rapide

```powershell
# détail produit
Invoke-RestMethod http://localhost:8088/api/produits/mil

# ajouter un produit
Invoke-RestMethod -Uri http://localhost:8088/api/produits -Method Post -ContentType "application/json" -Body '{"nom":"tomate","prixKgXof":600}'

# passer une commande
Invoke-RestMethod -Uri http://localhost:8088/api/commandes -Method Post -ContentType "application/json" -Body '{"produit":"arachide","quantiteKg":100}'

# lister les commandes
Invoke-RestMethod http://localhost:8088/api/commandes

# météo
Invoke-RestMethod http://localhost:8088/api/meteo/Dakar
```

## Notes

- Un 400 sur `POST /api/commandes` signifie généralement un body manquant/invalide ou un produit inconnu (le message d'erreur est renvoyé).
- `/api/commandes` accepte **POST** (créer) et **GET** (lister) — un GET navigateur sur la racine n'est pas un endpoint.
- Les bases H2 sont en mémoire : les données sont perdues au redémarrage (les produits de départ sont rechargés au démarrage).
- Pour basculer RestTemplate -> Feign : `commandes.client: feign` dans `config-repo/commandes-service.yml`, puis redémarrer config-server et commandes-service (ou `POST /actuator/refresh` sur commandes-service).
