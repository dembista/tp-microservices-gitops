# Accès & commandes (Argo CD / tp-microservices)

Documentation simple pour voir l'état du déploiement GitOps et accéder aux services.

## Où c'est déployé

| Élément | Valeur |
|---|---|
| Cluster | kind `kind` (contexte `kind-kind`) |
| API Kubernetes | `https://127.0.0.1:25643` |
| Argo CD | namespace `argocd`, application `tp-microservices` (auto-sync, prune, self-heal) |
| Application | namespace `tp-microservices` : `config-server`, `eureka-server`, `gateway`, `produits-service` (x2), `commandes-service`, `meteo-service` |
| Dépôt GitOps | https://github.com/dembista/tp-microservices-gitops (manifests dans `k8s/`) |

## Voir l'état

```powershell
kubectl config get-contexts                  # contextes/clusters
kubectl config current-context               # => kind-kind
kind get clusters                            # desktop, kind

kubectl get ns
kubectl get pods,svc -n argocd
kubectl get pods,svc -n tp-microservices
kubectl logs -n tp-microservices deploy/gateway --tail=20
```

| Commande | Rôle |
|---|---|
| `kubectl config get-contexts` | Liste tous les contextes kubeconfig disponibles (cluster + utilisateur + namespace). Permet de voir sur quel cluster on peut agir. |
| `kubectl config current-context` | Affiche le contexte actif (celui utilisé par les commandes `kubectl`). Ici : `kind-kind`. |
| `kind get clusters` | Liste les clusters Kubernetes locaux créés avec kind (ex. `desktop`, `kind`). |
| `kubectl get ns` | Liste les namespaces du cluster (séparation logique des ressources : `argocd`, `tp-microservices`, etc.). |
| `kubectl get pods,svc -n argocd` | Affiche les pods et services du namespace `argocd` pour vérifier qu'Argo CD tourne correctement. |
| `kubectl get pods,svc -n tp-microservices` | Affiche les pods et services de l'application microservices (état `Running`, restarts, IP/ports). |
| `kubectl logs -n tp-microservices deploy/gateway --tail=20` | Affiche les 20 dernières lignes de logs du déploiement `gateway` pour diagnostiquer le routage/Eureka/config. |

## Accéder aux services

> Les commandes `port-forward` bloquent le terminal : les lancer dans un terminal séparé.

### Argo CD (UI)

```powershell
kubectl port-forward svc/argocd-server -n argocd 9443:443
# UI Argo CD: https://localhost:9443 (admin / secret argocd-initial-admin-secret)
```

| Commande / élément | Rôle |
|---|---|
| `kubectl port-forward svc/argocd-server -n argocd 9443:443` | Crée un tunnel local `localhost:9443` -> service `argocd-server:443` dans le cluster. Permet d'ouvrir l'UI Argo CD depuis le navigateur. |
| `https://localhost:9443` | URL de l'interface Argo CD (accepter le certificat auto-signé en local). |
| `admin` | Utilisateur par défaut d'Argo CD. |
| `argocd-initial-admin-secret` | Secret Kubernetes contenant le mot de passe initial admin. |

Récupérer le mot de passe initial (PowerShell) :

```powershell
$pw = kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}"
[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($pw))
```

| Commande | Rôle |
|---|---|
| `kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}"` | Lit le secret et extrait le mot de passe encodé en base64. |
| `[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($pw))` | Décode le mot de passe base64 en texte lisible. |

### Gateway (API microservices)

```powershell
kubectl port-forward svc/gateway -n tp-microservices 18088:8088
# http://localhost:18088/api/produits  |  /api/meteo/dakar
```

| Commande / élément | Rôle |
|---|---|
| `kubectl port-forward svc/gateway -n tp-microservices 18088:8088` | Crée un tunnel local `localhost:18088` -> service `gateway:8088`. Permet d'appeler l'API via la gateway comme point d'entrée unique. |
| `http://localhost:18088/api/produits` | Teste la route gateway -> `produits-service` (liste des produits). |
| `http://localhost:18088/api/meteo/dakar` | Teste la route gateway -> `meteo-service` (météo de Dakar). |

## Vérification rapide (optionnel)

```powershell
# état de synchro Argo CD
kubectl get applications -n argocd

# détail d'un pod en erreur
kubectl describe pod -n tp-microservices <nom-pod>

# logs d'un service
kubectl logs -n tp-microservices deploy/produits-service --tail=50
```

| Commande | Rôle |
|---|---|
| `kubectl get applications -n argocd` | Vérifie l'état de l'application Argo CD (`Synced` / `Healthy`). |
| `kubectl describe pod -n tp-microservices <nom-pod>` | Affiche le détail d'un pod (events, erreurs image/config, raisons de crash). |
| `kubectl logs -n tp-microservices deploy/produits-service --tail=50` | Affiche les logs récents d'un microservice pour le diagnostic. |
