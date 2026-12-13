
pipeline {
    agent any

    // Maven configuration from Jenkins Global Tools
    tools {
        maven 'Maven-3.9'
    }

    stages {

        // Stage 1: Checkout source code from GitHub
        stage('Checkout') {
            steps {
                echo 'Checking out NBC Banking source code'
                checkout scm
            }
        }

        // Stage 2: Verify Java and Maven
        stage('Check Environment') {
            steps {
                echo 'Checking Java and Maven versions'
                bat 'java -version'
                bat 'mvn -version'
            }
        }

        // Stage 3: Second developer reviews the code
        stage('Code Review Approval') {
            steps {
                script {
                    def approval = input(
                        message: 'Please review NBC Banking code. Approve to continue with Maven build.',
                        ok: 'Approve and Continue',
                        submitter: 'reviewer',
                        submitterParameter: 'APPROVED_BY'
                    )

                    echo "Code approved by: ${approval}"
                }
            }
        }

        // Stage 4: Build all six microservices
        stage('Maven Build') {
            steps {
                echo 'Code review approved. Starting Maven build.'

                dir('AccountCreationService') {
                    bat 'mvn clean package'
                }

                dir('API-GateWay') {
                    bat 'mvn clean package'
                }

                dir('Config-Server') {
                    bat 'mvn clean package'
                }

                dir('CustomerCreationService') {
                    bat 'mvn clean package'
                }

                dir('Service-Registry') {
                    bat 'mvn clean package'
                }

                dir('TransactionService') {
                    bat 'mvn clean package'
                }
            }
        }
    }

    post {
        success {
            echo 'All six microservices built successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }

        always {
            echo 'NBC Banking CI pipeline execution completed.'
        }
    }
}
