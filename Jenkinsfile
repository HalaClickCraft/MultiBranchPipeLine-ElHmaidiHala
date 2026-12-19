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
            slackSend(
                channel: '#jenkins-builds',
                color: 'good',
                message: "SUCCESS: Job '${env.JOB_NAME} [${env.BUILD_NUMBER}]' on branch ${env.BRANCH_NAME ?: 'SlackPipeLine-ElhmaidiHala'} (${env.BUILD_URL})"
            )
        }
        failure {
            slackSend(
                channel: '#jenkins-builds',
                color: 'danger',
                message: "FAILURE: Job '${env.JOB_NAME} [${env.BUILD_NUMBER}]' failed. Check logs: ${env.BUILD_URL}console"
            )
        }
    }
}
}
