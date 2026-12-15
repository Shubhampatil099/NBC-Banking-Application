
pipeline {
    agent any

    // Maven configuration from Jenkins Global Tools
    tools {
        maven 'Maven-3.9'
    }

    environment {
        DOCKER_TAG = "${BUILD_NUMBER}"
    }

    stages {

        // Stage 1: Checkout source code from GitHub
        stage('Checkout') {
            steps {
                echo 'Checking out NBC Banking source code'
                checkout scm
            }
        }

        // Stage 2: Verify Java, Maven and Docker
        stage('Check Environment') {
            steps {
                echo 'Checking Java, Maven and Docker versions'
                bat 'java -version'
                bat 'mvn -version'
                bat 'docker --version'
                bat 'docker info'
            }
        }

        // Stage 3: Code Review Approval
        stage('Code Review Approval') {
            steps {
                script {
                    def approval = input(
                        message: 'Please review NBC Banking code. Approve to continue with Maven and Docker build.',
                        ok: 'Approve and Continue',
                        submitter: 'reviewer',
                        submitterParameter: 'APPROVED_BY'
                    )

                    echo "Code approved by: ${approval}"
                }
            }
        }

        // Stage 4: Build microservices using Maven
        stage('Maven Build') {
            steps {
                echo 'Starting Maven build'

                dir('Service-Registry') {
                    bat 'mvn clean package'
                }

                dir('Config-Server') {
                    bat 'mvn clean package'
                }

                dir('API-GateWay') {
                    bat 'mvn clean package'
                }
            }
        }

        // Stage 5: Build Docker images
        stage('Docker Build') {
            steps {
                echo 'Starting Docker image creation'

                dir('Service-Registry') {
                    bat 'docker build -t nbc-service-registry:%DOCKER_TAG% .'
                }

                dir('Config-Server') {
                    bat 'docker build -t nbc-config-server:%DOCKER_TAG% .'
                }

                dir('API-GateWay') {
                    bat 'docker build -t nbc-api-gateway:%DOCKER_TAG% .'
                }

                echo 'All three Docker images created successfully'
            }
        }
    }

    post {
        success {
            echo 'Maven build and Docker image creation completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }

        always {
            echo 'NBC Banking CI pipeline execution completed.'
        }
    }
}
