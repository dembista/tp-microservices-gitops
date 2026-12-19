# produits-service

Catalogue des produits agricoles (prix au kg, XOF). Données persistées en H2 (mémoire).

## Ports
- 8081 (instance 1)
- 8083 (instance 2, lancée avec `--server.port=8083`)

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/produits` | Liste des produits |
| POST | `/api/produits` | Ajoute un produit |
| GET | `/api/produits/{nom}` | Détail d'un produit (inclut `instance` = port répondant) |
| GET | `/api/produits/instance` | Port de l'instance courante |
| GET | `/api/produits/config` | Valeur `message.bienvenue` (config-server) |

### Exemples

Lister :
```powershell
Invoke-RestMethod http://localhost:8088/api/produits
```

Ajouter :
```powershell
Invoke-RestMethod -Uri http://localhost:8088/api/produits -Method Post -ContentType "application/json" -Body '{"nom":"tomate","prixKgXof":600}'
```

Détail :
```powershell
Invoke-RestMethod http://localhost:8088/api/produits/arachide
# -> {"nom":"arachide","prixKgXof":500,"instance":"8081"}
```

Produit inconnu -> `404`.

## Données / H2
- JDBC : `jdbc:h2:mem:produitsdb`
- User : `sa` / mot de passe : (vide)
- Console : http://localhost:8081/h2-console (ou via gateway `/produits-service/h2-console`)
- Seed au démarrage (`DataLoader`) si table vide : arachide (500), mil (300), oignon (400).

## Code (principaux fichiers)
- `ProduitController` : endpoints REST
- `ProduitEntity` / `ProduitRepository` : JPA/H2
- `DataLoader` : données initiales
- `ProduitsServiceApplication` : `@OpenAPIDefinition` (serveurs Gateway + direct)

## Configuration
`config-repo/produits-service.yml` : datasource H2, console H2, `message.bienvenue`, `server.error.include-message`.
`application.yml` local : port 8081, import config-server, Eureka.
