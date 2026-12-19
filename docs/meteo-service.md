# meteo-service

Service simple retournant une météo (ville, température, ciel), valeurs pilotées par configuration.

## Port
- 8082

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/meteo` | Exemples (Dakar, Thies, Saint-Louis) |
| GET | `/api/meteo/{ville}` | Météo pour une ville |

### Exemples

```powershell
Invoke-RestMethod http://localhost:8088/api/meteo
Invoke-RestMethod http://localhost:8088/api/meteo/Dakar
```

Réponse :
```json
{"ville":"Dakar","temperature":34,"ciel":"nuageux"}
```

## Configuration
`config-repo/meteo-service.yml` (valeurs par défaut si absentes : 31 / ensoleille) :
```yaml
meteo:
  temperature: 34
  ciel: "nuageux"
```

`application.yml` local : port 8082, import config-server, Eureka, springdoc.

## Code
- `MeteoController` : endpoints
- `MeteoServiceApplication` : `@OpenAPIDefinition` (serveurs Gateway + direct)
