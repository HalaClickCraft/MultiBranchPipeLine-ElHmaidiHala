# Rapport TP — Analyse SAST avec SonarQube (Docker) & Jenkins

**Établissement :** EMSI — 5DDSIT  
**Élément de Module :** DevOps  
**Encadré par :** Pr. KOUISSI Mohamed  
**Année Universitaire :** 2026/2027  
**Réalisé par :** Hala El Hmaidi (`halaelhmaidi1@gmail.com`)  
**Dépôt GitHub :** https://github.com/HalaClickCraft/MultiBranchPipeLine-ElHmaidiHala  
**Branche :** `SonarQubePipeLine-ElhmaidiHala`

---

## 1. Objectif du TP

L'objectif de ce TP est de mettre en place une **analyse statique de sécurité (SAST)** avec **SonarQube** (déployé via **Docker**) et de l'intégrer dans un pipeline CI **Jenkins** afin de détecter automatiquement les vulnérabilités, bugs et mauvaises pratiques dans le code source Java/Maven.

---

## 2. Architecture & Prérequis

- **Jenkins** exécuté dans Docker (`jenkins`, port `8080`)
- **SonarQube Community Build** exécuté dans Docker (`sonarqube`, port `9000`)
- **Réseau Docker partagé** (`sonar-net`) permettant à Jenkins de joindre directement SonarQube via `http://sonarqube:9000`
- **Plugins Jenkins :** `SonarQube Scanner for Jenkins`, `GitHub Integration`
- **Outil Jenkins :** `Maven3`

Commandes Docker utilisées :
```bash
docker network create sonar-net
docker network connect sonar-net jenkins
docker run -d --name sonarqube --network sonar-net -p 9000:9000 sonarqube:community
```

---

## 3. Code vulnérable analysé (`VulnerableDemo.java`)

Afin de tester la détection SAST de SonarQube, la classe [`src/main/java/com/emsi/devops/VulnerableDemo.java`](src/main/java/com/emsi/devops/VulnerableDemo.java) contient volontairement plusieurs vulnérabilités et mauvaises pratiques :

| Catégorie | Vulnérabilité / Mauvaise pratique | Méthode / Emplacement |
| :--- | :--- | :--- |
| Identifiants codés en dur | `DB_USER`, `DB_PASSWORD`, `API_KEY` en clair | Attributs `static final` |
| Injection SQL | Concaténation directe dans une requête SQL | `findUserByUsername()` |
| XSS réfléchi | Donnée utilisateur injectée sans échappement HTML | `renderGreetingHtml()` |
| Cryptographie faible | Utilisation de l'algorithme de hachage `MD5` | `hashPasswordWeak()` |
| Aléatoire non sécurisé | Utilisation de `java.util.Random` pour un token | `generateResetToken()` |
| Injection de commande OS | Concaténation dans `Runtime.getRuntime().exec()` | `runPingCommand()` |
| Mauvaises pratiques | Champ inutilisé (`unusedCounter`), bloc `catch` vide | `divideUnsafe()` |

La compilation et les tests unitaires JUnit 5 passent sans erreur (`mvn clean test` → `BUILD SUCCESS`, 3/3 tests réussis).

---

## 4. Configuration de SonarQube et Jenkins

1. **SonarQube (`http://localhost:9000`) :**
   - Connexion initiale (`admin` / `admin`) et changement du mot de passe.
   - Génération d'un token d'analyse (`jenkins-sonar`) dans **Security → Tokens**.
2. **Jenkins (`http://localhost:8080`) :**
   - Installation du plugin **SonarQube Scanner for Jenkins**.
   - Ajout du token en tant qu'identifiant **Secret text** (`sonar-token`).
   - Configuration dans **Manage Jenkins → System → SonarQube servers** :
     - **Name :** `SonarQube`
     - **Server URL :** `http://sonarqube:9000`
     - **Server authentication token :** `sonar-token`

---

## 5. Pipeline CI (`Jenkinsfile`)

Le fichier `Jenkinsfile` présent sur la branche `SonarQubePipeLine-ElhmaidiHala` exécute les étapes suivantes :
1. **Checkout :** récupération du code source depuis GitHub (`checkout scm`).
2. **Build :** compilation du projet Maven (`mvn clean compile`).
3. **Test :** exécution des tests unitaires JUnit 5 (`mvn test`).
4. **SonarQube Analysis :** exécution du scan SAST avec `withSonarQubeEnv('SonarQube')` :
   ```groovy
   mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
       -Dsonar.projectKey=sonarqube-pipeline-elhmaidi \
       -Dsonar.projectName="SonarQubePipeLine-ElhmaidiHala"
   ```
5. **Package :** génération du JAR exécutable (`mvn package -DskipTests`).

Le fichier `sonar-project.properties` définit les métadonnées du projet (`sonarqube-pipeline-elhmaidi`).

---

## 6. Captures d'exécution

> **À compléter après l'exécution du pipeline sur Jenkins :** ajoutez vos captures dans le dossier `images/` puis décommentez ou vérifiez les liens ci-dessous.

- **Exécution du pipeline Jenkins (`SonarQubePipeLine-ElhmaidiHala`) :**
  `<!-- ![Jenkins SonarQube Pipeline](images/sonar-01-jenkins-build.png) -->`
- **Tableau de bord SonarQube (`http://localhost:9000`) :**
  `<!-- ![SonarQube Dashboard](images/sonar-02-dashboard.png) -->`
- **Vulnérabilités et Security Hotspots détectés :**
  `<!-- ![SonarQube Issues](images/sonar-03-issues.png) -->`

---

## 7. Conclusion

L'intégration de **SonarQube (Docker)** dans le pipeline CI **Jenkins** permet d'automatiser l'analyse SAST à chaque mise à jour du dépôt GitHub, d'identifier rapidement les failles de sécurité (injection SQL, XSS, identifiants en dur, MD5, injection de commande) ainsi que les mauvaises pratiques avant la mise en production.
