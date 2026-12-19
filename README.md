# TP Jenkins Multibranch Pipeline — EMSI 5DDSIT

**Élément de Module :** DevOps  
**Encadré par :** Pr. KOUISSI Mohamed  
**Année Universitaire :** 2026/2027  
**Réalisé par :** Hala El Hmaidi (`halaelhmaidi1@gmail.com`)

---

## 1. Objectif du TP & Stratégie de Branches

L'objectif de ce TP est de mettre en place un **Multibranch Pipeline** dans **Jenkins**, connecté à un dépôt **GitHub** contenant plusieurs branches (`main` et `dev`), et déclenché automatiquement à chaque `git push` grâce à un **GitHub Webhook** et l'outil de tunneling **ngrok**.

### Stratégie de branches :
* **`main` :** Branche principale de production (`PRODUCTION (main)`).
* **`dev` :** Branche de développement (`DEVELOPPEMENT (dev)`), permettant de tester les nouvelles évolutions avant leur fusion dans `main`.

---

## 2. Explication du `Jenkinsfile` (Exécution Conditionnelle)

Le fichier `Jenkinsfile` est présent sur chaque branche et adapte son exécution grâce aux directives `when { branch ... }` :

1. **Checkout :** Affiche la branche courante (`env.BRANCH_NAME`) et clone les sources (`checkout scm`).
2. **Build :** Compile le projet (`mvn clean compile`).
3. **Test :** Exécute les tests unitaires JUnit 5 (`mvn test`).
4. **Package & Run :** Génère le JAR exécutable et l'exécute (`java -jar target/multibranch-pipeline-1.0-SNAPSHOT.jar`).
5. **Deploy to Dev :** Exécutée **uniquement** sur la branche `dev` (`when { branch 'dev' }`).
6. **Deploy to Production :** Exécutée **uniquement** sur la branche `main` (`when { branch 'main' }`).

---

## 3. Configuration dans Jenkins

1. Vérifier que le plugin **GitHub Integration Plugin** est installé dans **Manage Jenkins → Plugins** et que l'outil `Maven3` est configuré dans **Manage Jenkins → Tools**.
2. Cliquer sur **New Item** → nommer le projet `MultiBranchPipeLine` → sélectionner **Multibranch Pipeline** → **OK**.
3. Dans **Branch Sources** → **Add source** → **GitHub** :
   * **Repository HTTPS URL :** `https://github.com/HalaClickCraft/MultiBranchPipeLine-ElHmaidiHala.git`
   * **Credentials :** `- none -` (dépôt public) ou votre Token GitHub (si privé).
4. Dans **Build Configuration** :
   * **Mode :** `by Jenkinsfile`
   * **Script Path :** `Jenkinsfile`
5. Cliquer sur **Save**. Jenkins scanne le dépôt, détecte automatiquement `main` et `dev`, et lance les builds correspondants.

---

## 4. Déclenchement Automatique via ngrok & GitHub Webhook

1. Exposer le serveur Jenkins local (port `8080`) sur Internet avec **ngrok** :
   ```bash
   ngrok http 8080
   ```
2. Récupérer l'URL publique générée (ex : `https://xxxx.ngrok-free.app`).
3. Dans GitHub (**Settings → Webhooks → Add webhook**) :
   * **Payload URL :** `https://xxxx.ngrok-free.app/github-webhook/`
   * **Content type :** `application/json`
   * **Événement :** `Just the push event`
4. Vérifier la réponse **200 OK** dans *Recent Deliveries* sur GitHub et la réception dans **Manage Jenkins → System Log** (*`Received POST from GitHub...`*).

---

## 5. Captures d'Exécution

### 5.1. Journal de Scan du Dépôt (Scan Repository Log)
![Scan Repository Log](images/01-scan-repository-log.png)

### 5.2. Tableau des Branches (Multibranch Pipeline Status)
![Multibranch Status](images/02-multibranch-status.png)

### 5.3. Console Output — Branche `main`
![Console Output main](images/03-build-main.png)

### 5.4. Console Output — Branche `dev`
![Console Output dev](images/04-build-dev.png)

---

## 6. TP Intégration Slack (Branche `SlackPipeLine-ElhmaidiHala`)

Un rapport complet est également disponible dans [`Rapport_Integration_Slack.md`](Rapport_Integration_Slack.md).

### 6.1. Application Slack Jenkins créée
![Application Slack Jenkins créée](images/05-slack-app-ready.png)

### 6.2. Canal Slack `#jenkins-builds` avec Jenkins APP
![Canal Slack #jenkins-builds](images/06-slack-channel-jenkins-app.png)

### 6.3. Personal Access Token GitHub (API rate limit)
![GitHub PAT](images/07-github-pat.png)

### 6.4. Identifiants globaux Jenkins (`github-pat` et `slack-token`)
![Identifiants globaux Jenkins](images/08-jenkins-credentials.png)

### 6.5. Exécution réussie du Pipeline (`SlackPipeLine-ElhmaidiHala`)
![Exécution réussie du pipeline](images/09-jenkins-slack-pipeline-success.png)

---

## 7. Conclusion

La mise en place d'un **Multibranch Pipeline** combinée à un **GitHub Webhook** et à l'intégration **Slack** permet d'automatiser intégralement la validation, le déploiement conditionnel de chaque branche du dépôt GitHub et l'envoi de notifications en temps réel sur `#jenkins-builds`, offrant une visibilité immédiate sur la santé de chaque version du projet.
