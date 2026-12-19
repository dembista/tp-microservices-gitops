# TP Microservices — SunuAgri

Projet de TP Spring Boot / Spring Cloud (Eureka, Config Server, Gateway, OpenFeign/RestTemplate, Resilience4j, H2, Swagger).

## Documentation

La documentation complète est dans [`docs/`](docs/README.md) :

- [Vue d'ensemble & démarrage](docs/README.md)
- [Configuration centralisée](docs/configuration.md)
- [Eureka (découverte)](docs/eureka.md)
- [Gateway](docs/gateway.md)
- [produits-service](docs/produits-service.md)
- [commandes-service](docs/commandes-service.md)
- [meteo-service](docs/meteo-service.md)
- [API / Swagger](docs/api.md)
- [Exécution & dépannage](docs/run-and-troubleshooting.md)

## Démarrage rapide

```powershell
# ordre : config-server -> eureka -> services -> gateway
cd C:\Users\lenov\tp-microservices\config-server; .\mvnw.cmd spring-boot:run
```

Voir la commande complète dans [docs/README.md](docs/README.md).
