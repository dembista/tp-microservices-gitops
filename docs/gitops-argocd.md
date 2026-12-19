# GitOps Argo CD — tp-microservices (SunuAgri)

Adaptation du TP Argo CD (kubectl -> GitOps) au projet microservices Spring Cloud.

## Contenu
- k8s/ : manifests K8s (namespace, config-repo ConfigMap, config-server, eureka-server, gateway NodePort 8088, produits/commandes/meteo services)
- rgocd-application.yaml : Application Argo CD (auto-sync + self-heal + prune)
- */Dockerfile : images locales 	p/<service>:local
- code Spring Cloud : config-server, eureka-server, gateway, produits-service, commandes-service, meteo-service

## Étapes réalisées (sur kind kind-kind, docker-desktop)
1. **Dockerfiles** créés + jars packagés (mvnw -DskipTests package) + images buildées localement.
2. **Manifests k8s** dans k8s/ (ConfigMap config-repo monté dans config-server; services pointent vers config-server:8888 et eureka-server:8761 via env).
3. **Repo Git** initialisé et poussé: https://github.com/dembista/tp-microservices-gitops (branche main).
4. **Argo CD** installé (namespace rgocd), Application 	p-microservices appliquée (path: k8s, auto-sync/prune/self-heal, CreateNamespace).
5. **Sync** : Synced/Healthy. Pods Running (produits x2, commandes, meteo, gateway, eureka, config-server).
6. **Vérif** via gateway (in-cluster): /api/produits et /api/meteo/dakar OK.
7. **Fix GitOps** commité : gateway port aligné 8088 (config server override). Synced automatiquement.

## Commandes utiles
`powershell
# images (kind)
kind load docker-image tp/config-server:local tp/eureka-server:local tp/produits-service:local tp/commandes-service:local tp/meteo-service:local tp/gateway:local --name kind

# argocd
kubectl port-forward svc/argocd-server -n argocd 9443:443
argocd login localhost:9443 --username admin --password <secret> --insecure
kubectl apply -f argocd-application.yaml
argocd app get tp-microservices

# accès gateway
kubectl port-forward svc/gateway -n tp-microservices 18088:8088
Invoke-RestMethod http://localhost:18088/api/produits
Invoke-RestMethod http://localhost:18088/api/meteo/dakar

# changement GitOps (exemple): modifier k8s/produits-service.yaml puis
# git add/commit/push  -> Argo CD auto-sync
`

## Notes / pièges
- Config-server lit config-repo depuis un ConfigMap monté (/config-repo), pas depuis le chemin local ../config-repo.
- config-server/services utilisent les noms DNS K8s (config-server, eureka-server) via variables d'env (overrides Spring).
- Le gateway écoute sur **8088** (valeur poussée par config-server) ; le Service K8s mappe 8088 -> 8088.
- Synced != Healthy. Rollback GitOps = git revert + push (pas rgocd app rollback en auto-sync).
- Contexte utilisé: kind-kind (docker-desktop API n’était pas disponible au moment du TP).
