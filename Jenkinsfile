
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    environment {
        DOCKER_TAG = "${BUILD_NUMBER}"
        KUBECONFIG = 'C:\\Users\\TCS\\.kube\\config'
    }

    stages {

        // Stage 1: Checkout
        stage('Checkout') {
            steps {
                echo 'Checking out NBC Banking source code'
                checkout scm
            }
        }

        // Stage 2: Check Environment
        stage('Check Environment') {
            steps {
                echo 'Checking Java, Maven, Docker and Kubernetes'

                bat 'java -version'
                bat 'mvn -version'
                bat 'docker --version'
                bat 'docker info'
                bat 'kubectl version --client'
            }
        }

        // Stage 3: Code Review Approval
        stage('Code Review Approval') {
            steps {
                script {
                    def approval = input(
                        message: 'Please review NBC Banking code. Approve to continue.',
                        ok: 'Approve and Continue',
                        submitter: 'reviewer',
                        submitterParameter: 'APPROVED_BY'
                    )

                    echo "Code approved by: ${approval}"
                }
            }
        }

        // Stage 4: Maven Build - Three Services
        stage('Maven Build') {
            steps {
                echo 'Building three microservices'

                dir('Service-Registry') {
                    bat 'mvn clean package'
                }

                dir('Config-Server') {
                    bat 'mvn clean package'
                }

                dir('API-GateWay') {
                    bat 'mvn clean package'
                }

                echo 'Three Maven builds completed'
            }
        }

        // Stage 5: Docker Build - Three Images
        stage('Docker Build') {
            steps {
                echo 'Building three Docker images'

                dir('Service-Registry') {
                    bat 'docker build -t nbc-service-registry:%DOCKER_TAG% .'
                }

                dir('Config-Server') {
                    bat 'docker build -t nbc-config-server:%DOCKER_TAG% .'
                }

                dir('API-GateWay') {
                    bat 'docker build -t nbc-api-gateway:%DOCKER_TAG% .'
                }

                echo 'Three Docker images created successfully'
            }
        }

        // Stage 6: Docker Hub Push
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

                            echo 'Logging in to Docker Hub'

                            bat '''
                                @echo off
                                docker login -u "%DOCKER_USER%" --password-stdin < "%WORKSPACE%\\docker-token.tmp"
                                if errorlevel 1 exit /b 1
                            '''

                            echo 'Tagging Docker images'

                            bat 'docker tag nbc-service-registry:%DOCKER_TAG% %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'
                            bat 'docker tag nbc-config-server:%DOCKER_TAG% %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'
                            bat 'docker tag nbc-api-gateway:%DOCKER_TAG% %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'

                            echo 'Pushing Service Registry'
                            bat 'docker push %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'

                            echo 'Pushing Config Server'
                            bat 'docker push %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'

                            echo 'Pushing API Gateway'
                            bat 'docker push %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'

                            echo 'Three Docker images pushed successfully'

                        } finally {
                            echo 'Cleaning Docker credentials'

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

        // Stage 7: Kubernetes Deployment Approval
        stage('Kubernetes Deployment Approval') {
            steps {
                script {
                    input(
                        message: "Docker images are pushed. Approve Kubernetes deployment of Service Registry, Config Server and API Gateway for build ${env.BUILD_NUMBER}?",
                        ok: 'Approve and Deploy',
                        submitter: 'reviewer'
                    )
                }
            }
        }

        // Stage 8: Automatic Kubernetes Deployment
        stage('Deploy to Kubernetes') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    script {
                        echo 'Checking Kubernetes connection'

                        bat 'kubectl get nodes'

                        echo 'Preparing manifests with current build tag'

                        powershell '''
                            $ErrorActionPreference = "Stop"

                            $source = Join-Path $env:WORKSPACE "kubernetes"
                            $target = Join-Path $env:WORKSPACE "kubernetes-rendered"

                            New-Item -ItemType Directory -Force -Path $target | Out-Null

                            $items = @(
                                @{
                                    File = "service-registry.yml"
                                    Image = "nbc-service-registry"
                                },
                                @{
                                    File = "config-server.yml"
                                    Image = "nbc-config-server"
                                },
                                @{
                                    File = "api-gateway.yml"
                                    Image = "nbc-api-gateway"
                                }
                            )

                            foreach ($item in $items) {
                                $inputFile = Join-Path $source $item.File
                                $outputFile = Join-Path $target $item.File

                                if (!(Test-Path $inputFile)) {
                                    throw "Manifest not found: $inputFile"
                                }

                                $content = Get-Content $inputFile -Raw
                                $image = $item.Image

                                $pattern = "(?m)(image:\\s*)[^\\s]*" + [regex]::Escape($image) + ":[^\\s]+"

                                $replacement = '$1' + $env:DOCKER_USER + '/' + $image + ':' + $env:DOCKER_TAG

                                $updated = [regex]::Replace($content, $pattern, $replacement)

                                if ($updated -eq $content) {
                                    throw "Image reference not found for $image in $($item.File)"
                                }

                                Set-Content -Path $outputFile -Value $updated -Encoding UTF8
                            }

                            Write-Host "Prepared Kubernetes manifests for build $env:DOCKER_TAG"
                        '''

                        echo 'Deploying Service Registry'

                        bat 'kubectl apply -f kubernetes-rendered/service-registry.yml'
                        bat 'kubectl rollout status deployment/service-registry --timeout=180s'

                        echo 'Deploying Config Server'

                        bat 'kubectl apply -f kubernetes-rendered/config-server.yml'
                        bat 'kubectl rollout status deployment/config-server --timeout=180s'

                        echo 'Deploying API Gateway'

                        bat 'kubectl apply -f kubernetes-rendered/api-gateway.yml'
                        bat 'kubectl rollout status deployment/api-gateway --timeout=180s'

                        echo 'Checking Kubernetes resources'

                        bat 'kubectl get deployments'
                        bat 'kubectl get pods'
                        bat 'kubectl get services'
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'NBC Banking three-microservice CI/CD deployment completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Jenkins Console Output and Kubernetes logs.'
        }

        always {
            echo 'NBC Banking CI/CD pipeline execution completed.'
        }
    }
}
