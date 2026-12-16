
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
                bat 'kubectl config current-context'
                bat 'kubectl get nodes'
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

        // Stage 4: Maven Build - Six Services
        stage('Maven Build') {
            steps {
                echo 'Building all six microservices'

                dir('Service-Registry') {
                    bat 'mvn clean package'
                }

                dir('Config-Server') {
                    bat 'mvn clean package'
                }

                dir('API-GateWay') {
                    bat 'mvn clean package'
                }

                dir('AccountCreationService') {
                    bat 'mvn clean package'
                }

                dir('CustomerCreationService') {
                    bat 'mvn clean package'
                }

                dir('TransactionService') {
                    bat 'mvn clean package'
                }

                echo 'All six Maven builds completed'
            }
        }

        // Stage 5: Docker Build - Six Images
        stage('Docker Build') {
            steps {
                echo 'Building all six Docker images'

                dir('Service-Registry') {
                    bat 'docker build -t nbc-service-registry:%DOCKER_TAG% .'
                }

                dir('Config-Server') {
                    bat 'docker build -t nbc-config-server:%DOCKER_TAG% .'
                }

                dir('API-GateWay') {
                    bat 'docker build -t nbc-api-gateway:%DOCKER_TAG% .'
                }

                dir('AccountCreationService') {
                    bat 'docker build -t nbc-account-creation:%DOCKER_TAG% .'
                }

                dir('CustomerCreationService') {
                    bat 'docker build -t nbc-customer-creation:%DOCKER_TAG% .'
                }

                dir('TransactionService') {
                    bat 'docker build -t nbc-transaction-service:%DOCKER_TAG% .'
                }

                echo 'All six Docker images created successfully'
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

                            echo 'Tagging all six Docker images'

                            bat 'docker tag nbc-service-registry:%DOCKER_TAG% %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'
                            bat 'docker tag nbc-config-server:%DOCKER_TAG% %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'
                            bat 'docker tag nbc-api-gateway:%DOCKER_TAG% %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'
                            bat 'docker tag nbc-account-creation:%DOCKER_TAG% %DOCKER_USER%/nbc-account-creation:%DOCKER_TAG%'
                            bat 'docker tag nbc-customer-creation:%DOCKER_TAG% %DOCKER_USER%/nbc-customer-creation:%DOCKER_TAG%'
                            bat 'docker tag nbc-transaction-service:%DOCKER_TAG% %DOCKER_USER%/nbc-transaction-service:%DOCKER_TAG%'

                            echo 'Pushing Service Registry'
                            bat 'docker push %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'

                            echo 'Pushing Config Server'
                            bat 'docker push %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'

                            echo 'Pushing API Gateway'
                            bat 'docker push %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'

                            echo 'Pushing Account Creation Service'
                            bat 'docker push %DOCKER_USER%/nbc-account-creation:%DOCKER_TAG%'

                            echo 'Pushing Customer Creation Service'
                            bat 'docker push %DOCKER_USER%/nbc-customer-creation:%DOCKER_TAG%'

                            echo 'Pushing Transaction Service'
                            bat 'docker push %DOCKER_USER%/nbc-transaction-service:%DOCKER_TAG%'

                            echo 'All six Docker images pushed successfully'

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
                        message: "Docker images are pushed. Approve Kubernetes deployment of all six NBC Banking microservices for build ${env.BUILD_NUMBER}?",
                        ok: 'Approve and Deploy',
                        submitter: 'reviewer'
                    )
                }
            }
        }

        // Stage 8: Prepare Kubernetes Manifests
        stage('Prepare Kubernetes Manifests') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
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
                            },
                            @{
                                File = "account-creation.yml"
                                Image = "nbc-account-creation"
                            },
                            @{
                                File = "customer-creation.yml"
                                Image = "nbc-customer-creation"
                            },
                            @{
                                File = "transaction-service.yml"
                                Image = "nbc-transaction-service"
                            }
                        )

                        foreach ($item in $items) {

                            $inputFile = Join-Path $source $item.File
                            $outputFile = Join-Path $target $item.File

                            if (!(Test-Path $inputFile)) {
                                throw "Manifest not found: $inputFile"
                            }

                            # Read the manifest as individual lines. This prevents
                            # image replacement from consuming or changing adjacent YAML lines.
                            $lines = [System.IO.File]::ReadAllLines($inputFile)

                            $imageIndexes = @()

                            for ($lineNumber = 0; $lineNumber -lt $lines.Length; $lineNumber++) {
                                if ($lines[$lineNumber] -match '^[ \t]*image[ \t]*:') {
                                    $imageIndexes += $lineNumber
                                }
                            }

                            if ($imageIndexes.Count -ne 1) {
                                Write-Host "Source manifest: $inputFile"
                                Write-Host "Image entries found: $($imageIndexes.Count)"
                                Write-Host "----- Source manifest content -----"
                                $lines | ForEach-Object { Write-Host $_ }
                                Write-Host "-----------------------------------"

                                throw "Expected exactly one image entry in $($item.File), found $($imageIndexes.Count)"
                            }

                            if ([string]::IsNullOrWhiteSpace($env:DOCKER_USER)) {
                                throw "DOCKER_USER is empty. Check Jenkins Docker Hub credentials."
                            }

                            if ([string]::IsNullOrWhiteSpace($env:DOCKER_TAG)) {
                                throw "DOCKER_TAG is empty. Check Jenkins BUILD_NUMBER."
                            }

                            $imageLineIndex = $imageIndexes[0]
                            $indentMatch = [regex]::Match($lines[$imageLineIndex], '^[ \t]*')
                            $imageIndent = $indentMatch.Value
                            $newImage = "$($env:DOCKER_USER)/$($item.Image):$($env:DOCKER_TAG)"

                            # Replace only the image line; preserve all other YAML lines.
                            $lines[$imageLineIndex] = $imageIndent + "image: " + $newImage

                            $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
                            [System.IO.File]::WriteAllLines($outputFile, $lines, $utf8NoBom)

                            Write-Host "Prepared $($item.File) with image $newImage"
                        }

                        Write-Host "All six Kubernetes manifests prepared for build $env:DOCKER_TAG"
                    '''
                }
            }
        }

        // Stage 9: Automatic Kubernetes Deployment
        stage('Deploy to Kubernetes') {
            steps {
                script {

                    echo 'Checking Kubernetes connection'
                    bat 'kubectl get nodes'

                    echo 'Deploying Service Registry'

                    bat 'kubectl apply -f kubernetes-rendered/service-registry.yml'
                    bat 'kubectl rollout status deployment/service-registry --timeout=180s'

                    echo 'Deploying Config Server'

                    bat 'kubectl apply -f kubernetes-rendered/config-server.yml'
                    bat 'kubectl rollout status deployment/config-server --timeout=180s'

                    echo 'Deploying Account Creation Service'

                    bat 'kubectl apply -f kubernetes-rendered/account-creation.yml'
                    bat 'kubectl rollout status deployment/account-creation --timeout=180s'

                    echo 'Deploying Customer Creation Service'

                    bat 'kubectl apply -f kubernetes-rendered/customer-creation.yml'
                    bat 'kubectl rollout status deployment/customer-creation --timeout=180s'

                    echo 'Deploying Transaction Service'

                    bat 'kubectl apply -f kubernetes-rendered/transaction-service.yml'
                    bat 'kubectl rollout status deployment/transaction-service --timeout=180s'

                    echo 'Deploying API Gateway'

                    bat 'kubectl apply -f kubernetes-rendered/api-gateway.yml'
                    bat 'kubectl rollout status deployment/api-gateway --timeout=180s'

                    echo 'Checking all six Kubernetes deployments'

                    bat 'kubectl get deployments'
                    bat 'kubectl get pods'
                    bat 'kubectl get services'
                }
            }
        }
    }

    post {
        success {
            echo 'NBC Banking six-microservice CI/CD deployment completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Jenkins Console Output and Kubernetes logs.'
        }

        always {
            echo 'NBC Banking CI/CD pipeline execution completed.'
        }
    }
}
