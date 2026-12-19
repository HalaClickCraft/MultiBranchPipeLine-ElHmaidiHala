# Rapport TP — Intégration Slack avec Jenkins (Multibranch Pipeline)

**Établissement :** EMSI — 5DDSIT  
**Élément de Module :** DevOps  
**Encadré par :** Pr. KOUISSI Mohamed  
**Année Universitaire :** 2026/2027  
**Réalisé par :** Hala El Hmaidi (`halaelhmaidi1@gmail.com`)  
**Dépôt GitHub :** https://github.com/HalaClickCraft/MultiBranchPipeLine-ElHmaidiHala  
**Branche :** `SlackPipeLine-ElhmaidiHala`  
**Canal Slack :** `#jenkins-builds`

---

## 1. Objectif du TP

L'objectif de ce TP est d'intégrer **Slack** dans un pipeline CI/CD **Jenkins (Multibranch Pipeline)** afin d'envoyer automatiquement une notification en temps réel dans le canal `#jenkins-builds` selon le résultat du build (`success` ou `failure`).

---

## 2. Étapes réalisées

### 2.1. Création de la branche dédiée
Une nouvelle branche a été créée conformément aux consignes :
```text
SlackPipeLine-ElhmaidiHala
```

### 2.2. Création et configuration de l'application Slack
1. Création et installation de l'application **Jenkins** dans le workspace Slack.
2. Création du canal **`#jenkins-builds`**.
3. Ajout de l'application **Jenkins** (`Jenkins APP`) dans le canal `#jenkins-builds`.

![Application Slack Jenkins créée](images/05-slack-app-ready.png)

![Canal Slack #jenkins-builds avec Jenkins APP](images/06-slack-channel-jenkins-app.png)

### 2.3. Configuration des identifiants dans Jenkins
1. Création d'un **Fine-grained Personal Access Token (GitHub)** pour éviter la limite anonyme de l'API GitHub (`60` requêtes/heure) et accélérer le déclenchement des builds.
2. Ajout de deux identifiants globaux dans **Manage Jenkins → Credentials → Global credentials** :
   - `github-pat` : accès authentifié à l'API GitHub.
   - `slack-token` : jeton d'authentification du bot Slack pour le plugin **Slack Notification**.
3. Sélection de `github-pat` dans **MultiBranchPipeLine → Configure → Branch Sources (GitHub)**.

![GitHub Personal Access Token](images/07-github-pat.png)

![Identifiants globaux Jenkins](images/08-jenkins-credentials.png)

### 2.4. Configuration du `Jenkinsfile`
Le script `Jenkinsfile` présent sur la branche `SlackPipeLine-ElhmaidiHala` définit les étapes suivantes :
1. **Checkout :** récupération des sources depuis GitHub (`checkout scm`).
2. **Build :** compilation du projet Maven (`mvn clean compile`).
3. **Test :** exécution des tests unitaires JUnit 5 (`mvn test`).
4. **Package & Run :** génération et exécution du JAR (`mvn package -DskipTests` puis `java -jar target/multibranch-pipeline-1.0-SNAPSHOT.jar`).
5. **Deploy to Dev / Deploy to Production :** étapes conditionnelles selon la branche (`dev` / `main`).
6. **Post Actions (Slack) :** notification automatique sur `#jenkins-builds` via `slackSend` :
   - `success` : couleur `good` avec nom du job, numéro de build, branche et URL.
   - `failure` : couleur `danger` avec lien direct vers la console de logs.

---

## 3. Difficultés rencontrées et solutions

| Problème rencontré | Cause | Solution appliquée |
| :--- | :--- | :--- |
| `unexpected token: }` à la compilation Groovy | Accolade fermante `}` en trop dans `Jenkinsfile` | Correction de la syntaxe du bloc `pipeline { ... }` |
| Builds bloqués/lents (`Jenkins-Imposed API Limiter`) | Accès anonyme à `api.github.com` limité à 60 req/h | Création et ajout du token `github-pat` dans Jenkins |
| `No such DSL method 'slackSend'` | Plugin **Slack Notification** non installé | Installation et configuration du plugin avec `slack-token` |

---

## 4. Résultats d'exécution

Après correction, le pipeline s'exécute rapidement et se termine avec succès :
- **Build Maven (`clean compile`) :** `BUILD SUCCESS`
- **Tests unitaires JUnit :** 3 tests exécutés, 0 échec
- **Packaging & exécution JAR :** `BUILD SUCCESS`
- **Statut du build Jenkins :** **#15 — SUCCESS** ✅

![Exécution réussie du pipeline dans Jenkins](images/09-jenkins-slack-pipeline-success.png)

---

## 5. Conclusion

L'intégration de **Slack** dans notre **Multibranch Pipeline Jenkins** permet de suivre en temps réel l'état des builds sur la branche `SlackPipeLine-ElhmaidiHala` directement depuis le canal `#jenkins-builds`, garantissant une réactivité immédiate en cas de succès ou d'échec.
