pipeline {
    agent any
    
    environment {
        // Docker registry configuration
        DOCKER_REGISTRY = credentials('docker-registry-url')
        DOCKER_CREDENTIALS = credentials('docker-registry-credentials')
        
        // AWS configuration
        AWS_REGION = 'us-east-1'
        AWS_CREDENTIALS = credentials('aws-credentials')
        ECS_CLUSTER = 'ecommerce-microservices-cluster'
        
        // Application version
        APP_VERSION = "${env.BUILD_NUMBER}"
        GIT_COMMIT_SHORT = sh(returnStdout: true, script: 'git rev-parse --short HEAD').trim()
        
        // Service names
        SERVICES = 'product-service,order-service,inventory-service,payment-service,notification-service'
    }
    
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 60, unit: 'MINUTES')
        timestamps()
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out source code...'
                checkout scm
                
                script {
                    env.GIT_COMMIT_MSG = sh(returnStdout: true, script: 'git log -1 --pretty=%B').trim()
                    echo "Building commit: ${env.GIT_COMMIT_SHORT}"
                    echo "Commit message: ${env.GIT_COMMIT_MSG}"
                }
            }
        }
        
        stage('Build Shared Libraries') {
            steps {
                echo 'Building shared libraries...'
                sh '''
                    mvn clean install -pl shared-libraries/shared-common \
                        -pl shared-libraries/shared-events \
                        -pl shared-libraries/shared-test-utils \
                        -DskipTests
                '''
            }
        }
        
        stage('Build Services') {
            parallel {
                stage('Build Product Service') {
                    steps {
                        echo 'Building Product Service...'
                        sh 'mvn clean package -pl product-service -DskipTests'
                    }
                }
                
                stage('Build Order Service') {
                    steps {
                        echo 'Building Order Service...'
                        sh 'mvn clean package -pl order-service -DskipTests'
                    }
                }
                
                stage('Build Inventory Service') {
                    steps {
                        echo 'Building Inventory Service...'
                        sh 'mvn clean package -pl inventory-service -DskipTests'
                    }
                }
                
                stage('Build Payment Service') {
                    steps {
                        echo 'Building Payment Service...'
                        sh 'mvn clean package -pl payment-service -DskipTests'
                    }
                }
                
                stage('Build Notification Service') {
                    steps {
                        echo 'Building Notification Service...'
                        sh 'mvn clean package -pl notification-service -DskipTests'
                    }
                }
            }
        }
        
        stage('Run Tests') {
            parallel {
                stage('Test Product Service') {
                    steps {
                        echo 'Testing Product Service...'
                        sh 'mvn test -pl product-service'
                    }
                    post {
                        always {
                            junit '**/product-service/target/surefire-reports/*.xml'
                        }
                    }
                }
                
                stage('Test Order Service') {
                    steps {
                        echo 'Testing Order Service...'
                        sh 'mvn test -pl order-service'
                    }
                    post {
                        always {
                            junit '**/order-service/target/surefire-reports/*.xml'
                        }
                    }
                }
                
                stage('Test Inventory Service') {
                    steps {
                        echo 'Testing Inventory Service...'
                        sh 'mvn test -pl inventory-service'
                    }
                    post {
                        always {
                            junit '**/inventory-service/target/surefire-reports/*.xml'
                        }
                    }
                }
                
                stage('Test Payment Service') {
                    steps {
                        echo 'Testing Payment Service...'
                        sh 'mvn test -pl payment-service'
                    }
                    post {
                        always {
                            junit '**/payment-service/target/surefire-reports/*.xml'
                        }
                    }
                }
                
                stage('Test Notification Service') {
                    steps {
                        echo 'Testing Notification Service...'
                        sh 'mvn test -pl notification-service'
                    }
                    post {
                        always {
                            junit '**/notification-service/target/surefire-reports/*.xml'
                        }
                    }
                }
            }
        }
        
        stage('Code Quality Analysis') {
            when {
                branch 'main'
            }
            steps {
                echo 'Running code quality analysis...'
                // Uncomment when SonarQube is configured
                // sh 'mvn sonar:sonar -Dsonar.projectKey=ecommerce-microservices'
                echo 'Code quality analysis skipped (SonarQube not configured)'
            }
        }
        
        stage('Build Docker Images') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                    branch pattern: 'release/.*', comparator: 'REGEXP'
                }
            }
            parallel {
                stage('Build Product Service Image') {
                    steps {
                        script {
                            echo 'Building Product Service Docker image...'
                            sh """
                                docker build -f product-service/Dockerfile \
                                    -t ${DOCKER_REGISTRY}/product-service:${APP_VERSION} \
                                    -t ${DOCKER_REGISTRY}/product-service:${GIT_COMMIT_SHORT} \
                                    -t ${DOCKER_REGISTRY}/product-service:latest \
                                    .
                            """
                        }
                    }
                }
                
                stage('Build Order Service Image') {
                    steps {
                        script {
                            echo 'Building Order Service Docker image...'
                            sh """
                                docker build -f order-service/Dockerfile \
                                    -t ${DOCKER_REGISTRY}/order-service:${APP_VERSION} \
                                    -t ${DOCKER_REGISTRY}/order-service:${GIT_COMMIT_SHORT} \
                                    -t ${DOCKER_REGISTRY}/order-service:latest \
                                    .
                            """
                        }
                    }
                }
                
                stage('Build Inventory Service Image') {
                    steps {
                        script {
                            echo 'Building Inventory Service Docker image...'
                            sh """
                                docker build -f inventory-service/Dockerfile \
                                    -t ${DOCKER_REGISTRY}/inventory-service:${APP_VERSION} \
                                    -t ${DOCKER_REGISTRY}/inventory-service:${GIT_COMMIT_SHORT} \
                                    -t ${DOCKER_REGISTRY}/inventory-service:latest \
                                    .
                            """
                        }
                    }
                }
                
                stage('Build Payment Service Image') {
                    steps {
                        script {
                            echo 'Building Payment Service Docker image...'
                            sh """
                                docker build -f payment-service/Dockerfile \
                                    -t ${DOCKER_REGISTRY}/payment-service:${APP_VERSION} \
                                    -t ${DOCKER_REGISTRY}/payment-service:${GIT_COMMIT_SHORT} \
                                    -t ${DOCKER_REGISTRY}/payment-service:latest \
                                    .
                            """
                        }
                    }
                }
                
                stage('Build Notification Service Image') {
                    steps {
                        script {
                            echo 'Building Notification Service Docker image...'
                            sh """
                                docker build -f notification-service/Dockerfile \
                                    -t ${DOCKER_REGISTRY}/notification-service:${APP_VERSION} \
                                    -t ${DOCKER_REGISTRY}/notification-service:${GIT_COMMIT_SHORT} \
                                    -t ${DOCKER_REGISTRY}/notification-service:latest \
                                    .
                            """
                        }
                    }
                }
            }
        }
        
        stage('Security Scan') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                }
            }
            steps {
                echo 'Running security scans on Docker images...'
                script {
                    def services = env.SERVICES.split(',')
                    services.each { service ->
                        echo "Scanning ${service}..."
                        // Uncomment when Trivy or similar tool is configured
                        // sh "trivy image ${DOCKER_REGISTRY}/${service}:${APP_VERSION}"
                    }
                }
                echo 'Security scan skipped (Trivy not configured)'
            }
        }
        
        stage('Push Docker Images') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                    branch pattern: 'release/.*', comparator: 'REGEXP'
                }
            }
            steps {
                script {
                    echo 'Logging into Docker registry...'
                    sh """
                        echo \${DOCKER_CREDENTIALS_PSW} | docker login ${DOCKER_REGISTRY} \
                            -u \${DOCKER_CREDENTIALS_USR} --password-stdin
                    """
                    
                    def services = env.SERVICES.split(',')
                    services.each { service ->
                        echo "Pushing ${service} images..."
                        sh """
                            docker push ${DOCKER_REGISTRY}/${service}:${APP_VERSION}
                            docker push ${DOCKER_REGISTRY}/${service}:${GIT_COMMIT_SHORT}
                            docker push ${DOCKER_REGISTRY}/${service}:latest
                        """
                    }
                }
            }
        }
        
        stage('Deploy to Development') {
            when {
                branch 'develop'
            }
            steps {
                echo 'Deploying to Development environment...'
                script {
                    deployToECS('dev', env.APP_VERSION)
                }
            }
        }
        
        stage('Deploy to Staging') {
            when {
                branch pattern: 'release/.*', comparator: 'REGEXP'
            }
            steps {
                echo 'Deploying to Staging environment...'
                script {
                    deployToECS('staging', env.APP_VERSION)
                }
            }
        }
        
        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                script {
                    timeout(time: 15, unit: 'MINUTES') {
                        input message: 'Deploy to Production?', ok: 'Deploy'
                    }
                    
                    echo 'Deploying to Production environment...'
                    deployToECS('prod', env.APP_VERSION)
                }
            }
        }
        
        stage('Verify Deployment') {
            when {
                anyOf {
                    branch 'main'
                    branch 'develop'
                    branch pattern: 'release/.*', comparator: 'REGEXP'
                }
            }
            steps {
                echo 'Verifying deployment...'
                script {
                    def environment = env.BRANCH_NAME == 'main' ? 'prod' : 
                                     env.BRANCH_NAME == 'develop' ? 'dev' : 'staging'
                    
                    def services = env.SERVICES.split(',')
                    services.each { service ->
                        verifyServiceHealth(environment, service)
                    }
                }
            }
        }
    }
    
    post {
        success {
            echo 'Pipeline completed successfully!'
            // Send success notification
            // slackSend(color: 'good', message: "Build ${env.BUILD_NUMBER} succeeded")
        }
        
        failure {
            echo 'Pipeline failed!'
            // Send failure notification
            // slackSend(color: 'danger', message: "Build ${env.BUILD_NUMBER} failed")
        }
        
        always {
            echo 'Cleaning up...'
            // Clean up Docker images to save space
            sh 'docker system prune -f'
            
            // Archive artifacts
            archiveArtifacts artifacts: '**/target/*.jar', allowEmptyArchive: true
            
            // Publish test results
            junit '**/target/surefire-reports/*.xml'
            
            // Clean workspace
            cleanWs()
        }
    }
}

// Helper function to deploy to ECS
def deployToECS(String environment, String version) {
    withCredentials([[$class: 'AmazonWebServicesCredentialsBinding', 
                      credentialsId: 'aws-credentials']]) {
        def services = env.SERVICES.split(',')
        
        services.each { service ->
            echo "Deploying ${service} to ${environment}..."
            
            // Update ECS task definition with new image
            sh """
                aws ecs describe-task-definition \
                    --task-definition ${service}-${environment} \
                    --region ${AWS_REGION} \
                    --query 'taskDefinition' > task-def.json
                
                # Update image in task definition
                jq '.containerDefinitions[0].image = "${DOCKER_REGISTRY}/${service}:${version}"' \
                    task-def.json > updated-task-def.json
                
                # Register new task definition
                aws ecs register-task-definition \
                    --cli-input-json file://updated-task-def.json \
                    --region ${AWS_REGION}
                
                # Update ECS service
                aws ecs update-service \
                    --cluster ${ECS_CLUSTER}-${environment} \
                    --service ${service}-${environment} \
                    --task-definition ${service}-${environment} \
                    --force-new-deployment \
                    --region ${AWS_REGION}
            """
            
            echo "${service} deployment initiated in ${environment}"
        }
    }
}

// Helper function to verify service health
def verifyServiceHealth(String environment, String service) {
    echo "Verifying ${service} health in ${environment}..."
    
    withCredentials([[$class: 'AmazonWebServicesCredentialsBinding', 
                      credentialsId: 'aws-credentials']]) {
        // Wait for service to stabilize
        sh """
            aws ecs wait services-stable \
                --cluster ${ECS_CLUSTER}-${environment} \
                --services ${service}-${environment} \
                --region ${AWS_REGION}
        """
        
        // Check service health
        def healthStatus = sh(
            returnStdout: true,
            script: """
                aws ecs describe-services \
                    --cluster ${ECS_CLUSTER}-${environment} \
                    --services ${service}-${environment} \
                    --region ${AWS_REGION} \
                    --query 'services[0].deployments[0].rolloutState' \
                    --output text
            """
        ).trim()
        
        if (healthStatus != 'COMPLETED') {
            error("${service} deployment failed with status: ${healthStatus}")
        }
        
        echo "${service} is healthy in ${environment}"
    }
}
