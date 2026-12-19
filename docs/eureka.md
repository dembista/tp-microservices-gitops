# Eureka Server (découverte de services)

## Rôle
Registre où chaque microservice s'enregistre au démarrage. Les clients (gateway, RestTemplate `@LoadBalanced`, Feign) résolvent un nom logique (`produits-service`) en instances réelles via Eureka.

## Configuration
- Port : `8761`
- Dashboard : http://localhost:8761

## Côté services
Chaque service déclare :
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
```

## Utilisation
- La gateway route avec `lb://produits-service` (load-balancer côté client).
- `commandes-service` appelle `http://produits-service/api/produits/{nom}` (RestTemplate `@LoadBalanced`) ou via `@FeignClient(name = "produits-service")`.
- Avec 2 instances produits (8081, 8083), les appels alternent entre les instances.

## Vérifications
- Ouvrir http://localhost:8761 : `PRODUITS-SERVICE`, `COMMANDES-SERVICE`, `GATEWAY`, `METEO-SERVICE` doivent apparaître sous *Instances currently registered*.
- Arrêter une instance : Eureka la retire après le délai de heartbeats ; le load-balancer cesse de l'utiliser.
