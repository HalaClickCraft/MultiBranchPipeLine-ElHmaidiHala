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
                echo "Branche courante : ${env.BRANCH_NAME ?: 'SonarQubePipeLine-ElhmaidiHala'}"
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

        stage('SonarQube Analysis') {
            steps {
                echo 'Analyse SAST avec SonarQube...'
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                            -Dsonar.projectKey=sonarqube-pipeline-elhmaidi \
                            -Dsonar.projectName="SonarQubePipeLine-ElhmaidiHala"
                    '''
                }
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging du projet Maven (JAR)...'
                sh 'mvn package -DskipTests'
            }
        }
    }

    post {
        success {
            echo "Pipeline SonarQube terminé avec succès ! Consultez les résultats sur http://localhost:9000"
        }
        failure {
            echo "Échec du pipeline SonarQube. Consultez les logs : ${env.BUILD_URL}console"
        }
    }
}
