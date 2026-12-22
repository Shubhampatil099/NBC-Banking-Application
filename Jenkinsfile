

```groovy
pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        DOCKER_TAG = "${BUILD_NUMBER}"
        KUBECONFIG = 'C:\\Users\\TCS\\.kube\\config'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out NBC Banking source code'
                checkout scm
            }
        }

        stage('Detect Changes') {
            steps {
                script {
                    def currentCommit = bat(
                        script: '@echo off\r\ngit rev-parse HEAD',
                        returnStdout: true
                    ).trim()

                    def previousCommit = env.GIT_PREVIOUS_SUCCESSFUL_COMMIT

                    if (!previousCommit) {
                        def hasParent = bat(
                            script: '@echo off\r\ngit rev-parse HEAD~1',
                            returnStatus: true
                        )

                        if (hasParent == 0) {
                            previousCommit = bat(
                                script: '@echo off\r\ngit rev-parse HEAD~1',
                                returnStdout: true
                            ).trim()
                        }
                    }

                    def services = [
                        'SERVICE_REGISTRY': [
                            folder: 'service-registry/',
                            manifest: 'kubernetes/service-registry.yml'
                        ],
                        'CONFIG_SERVER': [
                            folder: 'config-server/',
                            manifest: 'kubernetes/config-server.yml'
                        ],
                        'API_GATEWAY': [
                            folder: 'api-gateway/',
                            manifest: 'kubernetes/api-gateway.yml'
                        ],
                        'ACCOUNT_CREATION': [
                            folder: 'accountcreationservice/',
                            manifest: 'kubernetes/account-creation.yml'
                        ],
                        'CUSTOMER_CREATION': [
                            folder: 'customercreationservice/',
                            manifest: 'kubernetes/customer-creation.yml'
                        ],
                        'TRANSACTION_SERVICE': [
                            folder: 'transactionservice/',
                            manifest: 'kubernetes/transaction-service.yml'
                        ]
                    ]

                    def flags = [:]

                    services.keySet().each { key ->
                        flags["BUILD_${key}"] = false
                        flags["DEPLOY_${key}"] = false
                    }

                    if (!previousCommit) {
                        echo 'First build or no previous successful commit: selecting all services.'

                        services.keySet().each { key ->
                            flags["BUILD_${key}"] = true
                            flags["DEPLOY_${key}"] = true
                        }
                    } else {
                        def output = bat(
                            script: "@echo off\r\ngit diff --name-only ${previousCommit} ${currentCommit}",
                            returnStdout: true
                        ).trim()

                        def changed = output
                            ? output.readLines().collect {
                                it.trim().replace('\\', '/').toLowerCase()
                              }
                            : []

                        echo "Changed files:\n${changed.join('\n')}"

                        def sharedChange = changed.any { p ->
                            p == 'pom.xml' ||
                            p.startsWith('common/') ||
                            p.startsWith('shared/') ||
                            p.startsWith('common-library/') ||
                            p.startsWith('parent/')
                        }

                        def known = [
                            'service-registry/',
                            'config-server/',
                            'api-gateway/',
                            'accountcreationservice/',
                            'customercreationservice/',
                            'transactionservice/',
                            'kubernetes/'
                        ]

                        def unknownChange = changed.any { p ->
                            !known.any { prefix -> p.startsWith(prefix) } &&
                            p != 'jenkinsfile' &&
                            !p.startsWith('readme') &&
                            p != '.gitignore'
                        }

                        if (sharedChange || unknownChange) {
                            echo 'Shared or unclassified change: selecting all six services.'

                            services.keySet().each { key ->
                                flags["BUILD_${key}"] = true
                                flags["DEPLOY_${key}"] = true
                            }
                        } else {
                            services.each { key, config ->
                                def sourceChanged = changed.any {
                                    p -> p.startsWith(config.folder)
                                }

                                def manifestChanged = changed.contains(config.manifest)

                                if (sourceChanged) {
                                    flags["BUILD_${key}"] = true
                                    flags["DEPLOY_${key}"] = true
                                } else if (manifestChanged) {
                                    flags["DEPLOY_${key}"] = true
                                }
                            }
                        }
                    }

                    env.BUILD_SERVICE_REGISTRY = flags.BUILD_SERVICE_REGISTRY.toString()
                    env.DEPLOY_SERVICE_REGISTRY = flags.DEPLOY_SERVICE_REGISTRY.toString()

                    env.BUILD_CONFIG_SERVER = flags.BUILD_CONFIG_SERVER.toString()
                    env.DEPLOY_CONFIG_SERVER = flags.DEPLOY_CONFIG_SERVER.toString()

                    env.BUILD_API_GATEWAY = flags.BUILD_API_GATEWAY.toString()
                    env.DEPLOY_API_GATEWAY = flags.DEPLOY_API_GATEWAY.toString()

                    env.BUILD_ACCOUNT_CREATION = flags.BUILD_ACCOUNT_CREATION.toString()
                    env.DEPLOY_ACCOUNT_CREATION = flags.DEPLOY_ACCOUNT_CREATION.toString()

                    env.BUILD_CUSTOMER_CREATION = flags.BUILD_CUSTOMER_CREATION.toString()
                    env.DEPLOY_CUSTOMER_CREATION = flags.DEPLOY_CUSTOMER_CREATION.toString()

                    env.BUILD_TRANSACTION_SERVICE = flags.BUILD_TRANSACTION_SERVICE.toString()
                    env.DEPLOY_TRANSACTION_SERVICE = flags.DEPLOY_TRANSACTION_SERVICE.toString()

                    env.ANY_BUILD = services.keySet().any {
                        key -> flags["BUILD_${key}"]
                    } ? 'true' : 'false'

                    env.ANY_DEPLOY = services.keySet().any {
                        key -> flags["DEPLOY_${key}"]
                    } ? 'true' : 'false'

                    echo "Build flags: ${flags.findAll { k, v -> k.startsWith('BUILD_') && v }}"
                    echo "Deploy flags: ${flags.findAll { k, v -> k.startsWith('DEPLOY_') && v }}"
                }
            }
        }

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

        stage('Code Review Approval') {
            when {
                expression {
                    env.ANY_BUILD == 'true' || env.ANY_DEPLOY == 'true'
                }
            }
            steps {
                script {
                    def approval = input(
                        message: 'Please review NBC Banking changes. Approve to continue.',
                        ok: 'Approve and Continue',
                        submitter: 'reviewer',
                        submitterParameter: 'APPROVED_BY'
                    )

                    echo "Code approved by: ${approval}"
                }
            }
        }

        stage('Maven Build') {
            when {
                expression {
                    env.ANY_BUILD == 'true'
                }
            }
            steps {
                script {
                    if (env.BUILD_SERVICE_REGISTRY == 'true') {
                        dir('Service-Registry') {
                            bat 'mvn clean package'
                        }
                    }

                    if (env.BUILD_CONFIG_SERVER == 'true') {
                        dir('Config-Server') {
                            bat 'mvn clean package'
                        }
                    }

                    if (env.BUILD_API_GATEWAY == 'true') {
                        dir('API-GateWay') {
                            bat 'mvn clean package'
                        }
                    }

                    // Inject Oracle password securely for Account Creation tests.
                    if (env.BUILD_ACCOUNT_CREATION == 'true') {
                        withCredentials([
                            string(
                                credentialsId: 'oracle-db-password',
                                variable: 'ORACLE_DB_PASSWORD'
                            )
                        ]) {
                            dir('AccountCreationService') {
                                bat 'mvn clean package'
                            }
                        }
                    }

                    if (env.BUILD_CUSTOMER_CREATION == 'true') {
                        dir('CustomerCreationService') {
                            bat 'mvn clean package'
                        }
                    }

                    if (env.BUILD_TRANSACTION_SERVICE == 'true') {
                        dir('TransactionService') {
                            bat 'mvn clean package'
                        }
                    }
                }
            }
        }

        stage('Docker Build') {
            when {
                expression {
                    env.ANY_BUILD == 'true'
                }
            }
            steps {
                script {
                    if (env.BUILD_SERVICE_REGISTRY == 'true') {
                        dir('Service-Registry') {
                            bat 'docker build -t nbc-service-registry:%DOCKER_TAG% .'
                        }
                    }

                    if (env.BUILD_CONFIG_SERVER == 'true') {
                        dir('Config-Server') {
                            bat 'docker build -t nbc-config-server:%DOCKER_TAG% .'
                        }
                    }

                    if (env.BUILD_API_GATEWAY == 'true') {
                        dir('API-GateWay') {
                            bat 'docker build -t nbc-api-gateway:%DOCKER_TAG% .'
                        }
                    }

                    if (env.BUILD_ACCOUNT_CREATION == 'true') {
                        dir('AccountCreationService') {
                            bat 'docker build -t nbc-account-creation:%DOCKER_TAG% .'
                        }
                    }

                    if (env.BUILD_CUSTOMER_CREATION == 'true') {
                        dir('CustomerCreationService') {
                            bat 'docker build -t nbc-customer-creation:%DOCKER_TAG% .'
                        }
                    }

                    if (env.BUILD_TRANSACTION_SERVICE == 'true') {
                        dir('TransactionService') {
                            bat 'docker build -t nbc-transaction-service:%DOCKER_TAG% .'
                        }
                    }
                }
            }
        }

        stage('Docker Push') {
            when {
                expression {
                    env.ANY_BUILD == 'true'
                }
            }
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

                            bat '''
                                @echo off
                                docker login -u "%DOCKER_USER%" --password-stdin < "%WORKSPACE%\\docker-token.tmp"
                                if errorlevel 1 exit /b 1
                            '''

                            if (env.BUILD_SERVICE_REGISTRY == 'true') {
                                bat 'docker tag nbc-service-registry:%DOCKER_TAG% %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'
                                bat 'docker push %DOCKER_USER%/nbc-service-registry:%DOCKER_TAG%'
                            }

                            if (env.BUILD_CONFIG_SERVER == 'true') {
                                bat 'docker tag nbc-config-server:%DOCKER_TAG% %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'
                                bat 'docker push %DOCKER_USER%/nbc-config-server:%DOCKER_TAG%'
                            }

                            if (env.BUILD_API_GATEWAY == 'true') {
                                bat 'docker tag nbc-api-gateway:%DOCKER_TAG% %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'
                                bat 'docker push %DOCKER_USER%/nbc-api-gateway:%DOCKER_TAG%'
                            }

                            if (env.BUILD_ACCOUNT_CREATION == 'true') {
                                bat 'docker tag nbc-account-creation:%DOCKER_TAG% %DOCKER_USER%/nbc-account-creation:%DOCKER_TAG%'
                                bat 'docker push %DOCKER_USER%/nbc-account-creation:%DOCKER_TAG%'
                            }

                            if (env.BUILD_CUSTOMER_CREATION == 'true') {
                                bat 'docker tag nbc-customer-creation:%DOCKER_TAG% %DOCKER_USER%/nbc-customer-creation:%DOCKER_TAG%'
                                bat 'docker push %DOCKER_USER%/nbc-customer-creation:%DOCKER_TAG%'
                            }

                            if (env.BUILD_TRANSACTION_SERVICE == 'true') {
                                bat 'docker tag nbc-transaction-service:%DOCKER_TAG% %DOCKER_USER%/nbc-transaction-service:%DOCKER_TAG%'
                                bat 'docker push %DOCKER_USER%/nbc-transaction-service:%DOCKER_TAG%'
                            }
                        } finally {
                            bat '''
                                @echo off
                                if exist "%WORKSPACE%\\docker-token.tmp" del /f /q "%WORKSPACE%\\docker-token.tmp"
                                docker logout
                            '''
                        }
                    }
                }
            }
        }

        stage('Kubernetes Deployment Approval') {
            when {
                expression {
                    env.ANY_DEPLOY == 'true'
                }
            }
            steps {
                input(
                    message: "Approve deployment of changed NBC Banking services for build ${env.BUILD_NUMBER}?",
                    ok: 'Approve and Deploy',
                    submitter: 'reviewer'
                )
            }
        }

        stage('Prepare Kubernetes Manifests') {
            when {
                expression {
                    env.ANY_DEPLOY == 'true'
                }
            }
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
                            @{ Key="SERVICE_REGISTRY"; File="service-registry.yml"; Image="nbc-service-registry" },
                            @{ Key="CONFIG_SERVER"; File="config-server.yml"; Image="nbc-config-server" },
                            @{ Key="API_GATEWAY"; File="api-gateway.yml"; Image="nbc-api-gateway" },
                            @{ Key="ACCOUNT_CREATION"; File="account-creation.yml"; Image="nbc-account-creation" },
                            @{ Key="CUSTOMER_CREATION"; File="customer-creation.yml"; Image="nbc-customer-creation" },
                            @{ Key="TRANSACTION_SERVICE"; File="transaction-service.yml"; Image="nbc-transaction-service" }
                        )

                        foreach ($item in $items) {
                            if ([Environment]::GetEnvironmentVariable("DEPLOY_" + $item.Key) -ne "true") {
                                continue
                            }

                            $inputFile = Join-Path $source $item.File
                            $outputFile = Join-Path $target $item.File

                            if (!(Test-Path $inputFile)) {
                                throw "Manifest not found: $inputFile"
                            }

                            $lines = [System.IO.File]::ReadAllLines($inputFile)
                            $indexes = @()

                            for ($i = 0; $i -lt $lines.Length; $i++) {
                                if ($lines[$i] -match '^[ \t]*image[ \t]*:') {
                                    $indexes += $i
                                }
                            }

                            if ($indexes.Count -ne 1) {
                                throw "Expected exactly one image entry in $($item.File), found $($indexes.Count)"
                            }

                            if ([Environment]::GetEnvironmentVariable("BUILD_" + $item.Key) -eq "true") {
                                if ([string]::IsNullOrWhiteSpace($env:DOCKER_USER) -or
                                    [string]::IsNullOrWhiteSpace($env:DOCKER_TAG)) {
                                    throw "Docker username or build tag is empty."
                                }

                                $index = $indexes[0]
                                $indent = [regex]::Match($lines[$index], '^[ \t]*').Value

                                $lines[$index] = $indent + "image: " +
                                    $env:DOCKER_USER + "/" +
                                    $item.Image + ":" + $env:DOCKER_TAG
                            }

                            $utf8NoBom = New-Object System.Text.UTF8Encoding($false)

                            [System.IO.File]::WriteAllLines(
                                $outputFile,
                                $lines,
                                $utf8NoBom
                            )

                            Write-Host "Prepared $($item.File)"
                        }
                    '''
                }
            }
        }

        stage('Deploy to Kubernetes') {
            when {
                expression {
                    env.ANY_DEPLOY == 'true'
                }
            }
            steps {
                script {
                    bat 'kubectl get nodes'

                    if (env.DEPLOY_SERVICE_REGISTRY == 'true') {
                        bat 'kubectl apply -f kubernetes-rendered/service-registry.yml'
                        bat 'kubectl rollout status deployment/service-registry --timeout=180s'
                    }

                    if (env.DEPLOY_CONFIG_SERVER == 'true') {
                        bat 'kubectl apply -f kubernetes-rendered/config-server.yml'
                        bat 'kubectl rollout status deployment/config-server --timeout=180s'
                    }

                    if (env.DEPLOY_ACCOUNT_CREATION == 'true') {
                        bat 'kubectl apply -f kubernetes-rendered/account-creation.yml'
                        bat 'kubectl rollout status deployment/account-creation --timeout=180s'
                    }

                    if (env.DEPLOY_CUSTOMER_CREATION == 'true') {
                        bat 'kubectl apply -f kubernetes-rendered/customer-creation.yml'
                        bat 'kubectl rollout status deployment/customer-creation --timeout=180s'
                    }

                    if (env.DEPLOY_TRANSACTION_SERVICE == 'true') {
                        bat 'kubectl apply -f kubernetes-rendered/transaction-service.yml'
                        bat 'kubectl rollout status deployment/transaction-service --timeout=180s'
                    }

                    if (env.DEPLOY_API_GATEWAY == 'true') {
                        bat 'kubectl apply -f kubernetes-rendered/api-gateway.yml'
                        bat 'kubectl rollout status deployment/api-gateway --timeout=180s'
                    }

                    bat 'kubectl get deployments'
                    bat 'kubectl get pods'
                    bat 'kubectl get services'
                }
            }
        }
    }

    post {
        success {
            echo 'NBC Banking selective CI/CD pipeline completed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check Jenkins Console Output and Kubernetes logs.'
        }

        always {
            echo 'NBC Banking CI/CD pipeline execution completed.'
        }
    }
}
```

