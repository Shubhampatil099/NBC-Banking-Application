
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

                echo 'All Maven builds completed successfully'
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

        // Stage 6: Push Docker images to Docker Hub
        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    script {
                        try {
                            echo 'Preparing Docker Hub authentication'

                            // Create a temporary UTF-8 token file
                            powershell '''
                                $ErrorActionPreference = "Stop"

                                $token = $env:DOCKER_TOKEN.Trim()

                                if ([string]::IsNullOrWhiteSpace($token)) {
                                    throw "Docker Hub token is empty"
                                }

                                $tokenFile = Join-Path $env:WORKSPACE "docker-token.tmp"

                                $utf8 = New-Object System.Text.UTF8Encoding($false)

                                [System.IO.File]::WriteAllText(
                                    $tokenFile,
                                    $token,
                                    $utf8
                                )
                            '''

                            // Login to Docker Hub
                            echo 'Logging in to Docker Hub'

                            bat '''
                                @echo off
                                docker login -u "%DOCKER_USER%" --password-stdin < "%WORKSPACE%\\docker-token.tmp"

                                if errorlevel 1 exit /b 1
                            '''

                            echo 'Docker Hub login successful'

                            // Tag Docker images
                            echo 'Tagging Docker images'

                            bat 'docker tag nbc-service-registry:%DOCKER_TAG% %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'

                            bat 'docker tag nbc-config-server:%DOCKER_TAG% %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'

                            bat 'docker tag nbc-api-gateway:%DOCKER_TAG% %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'

                            // Push Service Registry
                            echo 'Pushing Service Registry image'

                            bat 'docker push %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'

                            // Push Config Server
                            echo 'Pushing Config Server image'

                            bat 'docker push %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'

                            // Push API Gateway
                            echo 'Pushing API Gateway image'

                            bat 'docker push %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'

                            echo 'All Docker images pushed successfully'

                        } finally {

                            // Remove temporary token file and logout
                            echo 'Cleaning up Docker credentials'

                            bat '''
                                @echo off

                                if exist "%WORKSPACE%\\docker-token.tmp" (
                                    del /f /q "%WORKSPACE%\\docker-token.tmp"
                                )

                                docker logout
                            '''
                        }
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'NBC Banking Maven build, Docker build and Docker Hub push completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }

        always {
            echo 'NBC Banking CI/CD pipeline execution completed.'
        }
    }
}
