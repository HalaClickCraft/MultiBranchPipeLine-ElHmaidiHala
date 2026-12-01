pipeline {
    agent any

    tools {
        maven 'Maven3'
    }

    options {
        skipDefaultCheckout(true)
    }

    stages {
        stage('Checkout') {
            steps {
                echo "Branche courante : ${env.BRANCH_NAME ?: 'main'}"
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Compilation du projet Maven...'
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Exécution des tests unitaires JUnit...'
                sh 'mvn test'
            }
        }

        stage('Package & Run') {
            steps {
                echo 'Packaging JAR et exécution...'
                sh 'mvn package -DskipTests'
                sh 'java -jar target/multibranch-pipeline-1.0-SNAPSHOT.jar'
            }
        }

        stage('Deploy to Dev') {
            when {
                branch 'dev'
            }
            steps {
                echo 'Déploiement automatique sur l environnement DEV...'
            }
        }

        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                echo 'Déploiement validé sur l environnement PRODUCTION...'
            }
        }
    }

    post {
        success {
            echo "Pipeline réussi sur la branche ${env.BRANCH_NAME ?: 'main'} !"
        }
        failure {
            echo "Échec du pipeline sur la branche ${env.BRANCH_NAME ?: 'main'}."
        }
    }
}
