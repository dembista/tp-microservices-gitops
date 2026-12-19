# API & Swagger

## Swagger agrégé (recommandé)
- http://localhost:8088/swagger-ui.html
- Sélecteur "Select a definition" : `produits-service` | `commandes-service` | `meteo-service`
- Sélecteur "Servers" : `Gateway (/)` (recommandé) ou URL directe du service.

## Swagger direct
- Produits : http://localhost:8081/swagger-ui.html
- Commandes : http://localhost:8084/swagger-ui.html
- Météo : http://localhost:8082/swagger-ui.html

## OpenAPI JSON (via gateway)
- `/produits-service/v3/api-docs`
- `/commandes-service/v3/api-docs`
- `/meteo-service/v3/api-docs`

## Résumé des endpoints

### Produits (`/api/produits`)
- `GET /api/produits` — liste
- `POST /api/produits` — ajouter
  ```json
  {"nom":"tomate","prixKgXof":600}
  ```
- `GET /api/produits/{nom}` — détail (404 si inconnu)
- `GET /api/produits/instance` — instance répondante
- `GET /api/produits/config` — message de config

### Commandes (`/api/commandes`)
- `POST /api/commandes` — passer une commande
  ```json
  {"produit":"arachide","quantiteKg":100}
  ```
- `GET /api/commandes` — lister les commandes persistées

### Météo (`/api/meteo`)
- `GET /api/meteo` — exemples
- `GET /api/meteo/{ville}` — météo d'une ville

## Erreurs courantes
- `405 Method Not Allowed` sur `/api/commandes` : utiliser POST (pas GET) pour créer.
- `400 Bad Request` sur POST commande : body JSON manquant/mauvais champ, ou produit inconnu (voir `message`).
- `Failed to fetch` dans Swagger : sélectionner le serveur `Gateway (/)` ; les URLs directes peuvent échouer selon CORS/réseau. Faire Ctrl+F5 si la définition affichée est ancienne.
