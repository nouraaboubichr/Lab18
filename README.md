# TP — Kubernetes ConfigMaps et Secrets

Application Spring Boot 3.2 / Java 17, endpoint /hello, /db-check (SELECT 1 avec MySQL), Dockerfile et manifestes. Les réponses ne révèlent jamais les identifiants, seulement la présence du mot de passe.

## 1. Construire et démarrer
```bash
minikube start
kubectl config use-context minikube
docker build -t spring-boot-demo:1.0 .
minikube image load spring-boot-demo:1.0
kubectl apply -f deployment-initial.yaml -f service.yaml
kubectl rollout status deployment/spring-boot-demo
kubectl port-forward svc/spring-boot-demo 8080:80
```
Ouvrir http://localhost:8080/hello. Valeurs par défaut : message local, environnement local et databasePasswordConfigured=false. Ctrl+C avant les étapes suivantes.

## 2. ConfigMap CLI et YAML
```bash
kubectl create configmap app-config --from-literal=app.message="Bonjour depuis ConfigMap!" --from-literal=app.environment=dev
kubectl get configmap app-config -o yaml
kubectl apply -f configmap-app.yaml
kubectl get configmap app-config-file -o yaml
```
Le ConfigMap CLI contient des clés à points. Pour envFrom, le manifeste utilise APP_MESSAGE et APP_ENVIRONMENT, qui correspondent aux propriétés Spring app.message et app.environment. Pour des clés à points, utiliser explicitement configMapKeyRef et un nom de variable valide.

## 3. Secrets (sans exposer les valeurs)
Générer des identifiants aléatoires de démonstration localement :
```bash
python scripts/create_secrets.py
kubectl create secret generic db-credentials --from-file=username=.secrets/username --from-file=password=.secrets/password --from-file=root-password=.secrets/root-password
kubectl apply -f secret-db.yaml
kubectl get secret db-credentials db-credentials-yaml
kubectl describe secret db-credentials-yaml
```
Le fichier généré secret-db.yaml utilise data/Base64 (JSON valide en YAML), et .secrets est ignoré par Git. Ne pas afficher les fichiers ni printenv. secret-db.example.yaml n'est qu'un exemple, ne pas l'appliquer. Base64 n'est pas un chiffrement. Restreindre RBAC, chiffrer au repos et ne jamais publier les vrais secrets.

## 4. MySQL et injection envFrom / valueFrom
```bash
kubectl apply -f mysql.yaml
kubectl rollout status deployment/mysql --timeout=300s
kubectl apply -f deployment.yaml
kubectl rollout status deployment/spring-boot-demo --timeout=300s
kubectl port-forward svc/spring-boot-demo 8080:80
```
Tester http://localhost:8080/hello (staging, mot de passe configuré) et http://localhost:8080/db-check (status UP après initialisation MySQL).
Le Deployment utilise envFrom pour la ConfigMap et secretKeyRef pour username/password. MySQL est éphémère (emptyDir) pour ce TP ; ne pas utiliser pour une base de production. La rotation des identifiants d'une base existante nécessite aussi une modification des comptes en base.

## 5. ConfigMap monté en fichier
Quitter port-forward.
```bash
kubectl apply -f configmap-properties.yaml
kubectl apply -f deployment-file.yaml
kubectl rollout status deployment/spring-boot-demo
kubectl exec deployment/spring-boot-demo -- ls /config
kubectl port-forward svc/spring-boot-demo 8080:80
```
Tester /hello : environnement production. Le volume monte /config/application.properties et SPRING_CONFIG_ADDITIONAL_LOCATION le charge. Le manifeste retire envFrom afin que les propriétés montées ne soient pas écrasées par les variables APP_MESSAGE/APP_ENVIRONMENT.
Alternative : kubectl create configmap app-properties --from-file=application.properties=app-properties.properties (si le ConfigMap n'existe pas encore).

## 6. Modifier sans rebuild
Quitter port-forward.
```bash
kubectl apply -f deployment.yaml
kubectl edit configmap app-config-file
kubectl rollout restart deployment/spring-boot-demo
kubectl rollout status deployment/spring-boot-demo
kubectl port-forward svc/spring-boot-demo 8080:80
```
Modifier APP_MESSAGE dans l'éditeur. Le nouveau /hello affiche le message modifié. Les variables d'environnement ne changent pas dans les conteneurs existants : un redémarrage est nécessaire. Les volumes ConfigMap (hors subPath) peuvent se rafraîchir avec délai, mais Spring Boot ne recharge pas automatiquement les propriétés au runtime.

## 7. Diagnostics / nettoyage
```bash
kubectl get pods,svc,configmaps
kubectl logs deployment/spring-boot-demo
kubectl delete -f deployment.yaml -f service.yaml -f mysql.yaml
kubectl delete configmap app-config app-config-file app-properties --ignore-not-found
kubectl delete secret db-credentials db-credentials-yaml --ignore-not-found
```
Effacer également les fichiers locaux de secrets si inutiles. Aucun secret réel n'est fourni dans l'archive.

## 8. Vérifications locales facultatives
```bash
mkdir -p local/classes
javac -d local/classes src/main/java/com/example/demo/ConfigView.java local/LocalCheck.java
java -cp local/classes LocalCheck
python -m pip install pyyaml
python local/check_manifests.py
```
Le test Java vérifie la logique sans afficher un secret ; les contrôles YAML sont statiques. Kubernetes, Docker, Maven, Spring Boot et MySQL ne sont pas exécutés dans l'environnement de création du ZIP. Le test de connexion réel est à effectuer sur votre cluster.
