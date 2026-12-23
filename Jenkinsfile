
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    environment {
        DOCKER_TAG = "${BUILD_NUMBER}"
        DOCKER_IMAGE = "nbc-account-creation"
        DOCKER_USER = "dockershubhampatil"
        KUBECONFIG = 'C:\\Users\\TCS\\.kube\\config'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out Account Creation Service'
                checkout scm
            }
        }

        stage('Check Environment') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'docker --version'
                bat 'kubectl get nodes'
            }
        }

        stage('Code Review Approval') {
            steps {
                input message: 'Approve Account Creation Service build?',
                      ok: 'Approve and Continue'
            }
        }

        stage('Maven Build') {
            steps {
                dir('accountcreationservice') {
                    withCredentials([
                        string(
                            credentialsId: 'oracle-db-password',
                            variable: 'ORACLE_DB_PASSWORD'
                        )
                    ]) {
                        bat 'mvn clean package'
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('accountcreationservice') {
                    bat 'docker build -t %DOCKER_USER%/%DOCKER_IMAGE%:%DOCKER_TAG% .'
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    bat '''
                        @echo off
                        echo %DOCKER_PASSWORD% | docker login -u %DOCKER_USERNAME% --password-stdin
                        if errorlevel 1 exit /b 1

                        docker push %DOCKER_USER%/%DOCKER_IMAGE%:%DOCKER_TAG%

                        docker logout
                    '''
                }
            }
        }

        stage('Kubernetes Deployment Approval') {
            steps {
                input message: 'Approve deployment of Account Creation Service?',
                      ok: 'Approve Deployment'
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                bat 'kubectl apply -f kubernetes/account-creation.yml'

                bat 'kubectl set image deployment/account-creation account-creation=%DOCKER_USER%/%DOCKER_IMAGE%:%DOCKER_TAG%'

                bat 'kubectl rollout status deployment/account-creation --timeout=180s'

                bat 'kubectl get pods'
                bat 'kubectl get services'
            }
        }
    }

    post {
        success {
            echo 'Account Creation Service CI/CD completed successfully!'
        }

        failure {
            echo 'Account Creation Service pipeline failed. Check Console Output.'
        }

        always {
            echo 'Account Creation Service pipeline execution completed.'
        }
    }
}
