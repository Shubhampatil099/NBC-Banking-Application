
pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out NBC Banking source code'
                checkout scm
            }
        }

        stage('Code Review Approval') {
            steps {
                script {
                    def approval = input(
                        message: 'Please review the NBC Banking code. Approve to continue with Maven build.',
                        ok: 'Approve and Continue',
                        submitter: 'reviewer',
                        submitterParameter: 'APPROVED_BY'
                    )

                    echo "Code approved by: ${approval}"
                }
            }
        }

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
    }
}
