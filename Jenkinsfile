pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    // Jenkins tourne en local : GitHub ne peut pas l'appeler (webhook),
    // donc Jenkins interroge GitHub toutes les 2 minutes.
    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        // A ADAPTER : votre identifiant Docker Hub
        DOCKERHUB_USER = 'votre-login-dockerhub'
        REGISTRY       = 'docker.io'
        IMAGE          = "${REGISTRY}/${DOCKERHUB_USER}/catalogue"
        IMAGE_TAG      = "${BUILD_NUMBER}"
        K8S_NAMESPACE  = 'catalogue'
    }

    stages {

        stage('1. Checkout GitHub') {
            steps {
                checkout scm
                sh 'git log -1 --oneline'
            }
        }

        stage('2. Build Maven') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('3. Tests unitaires') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('4. Analyse SonarQube') {
            steps {
                // 'sonarqube' = nom du serveur dans Administrer Jenkins > System
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn -B sonar:sonar -Dsonar.projectKey=catalogue'
                }
            }
        }

        stage('5. Quality Gate') {
            steps {
                // Attend le webhook SonarQube -> http://jenkins:8080/sonarqube-webhook/
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('6. Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/catalogue.jar', fingerprint: true
            }
        }

        stage('7. Build image Docker') {
            steps {
                sh 'docker build -t $IMAGE:$IMAGE_TAG -t $IMAGE:latest .'
                sh 'docker images $IMAGE'
            }
        }

        stage('8. Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin $REGISTRY
                        docker push $IMAGE:$IMAGE_TAG
                        docker push $IMAGE:latest
                    '''
                }
            }
            post {
                always {
                    sh 'docker logout $REGISTRY || true'
                }
            }
        }

        stage('9. Deploiement k3s') {
            steps {
                withCredentials([file(credentialsId: 'k3s-kubeconfig', variable: 'KUBECONFIG')]) {
                    sh '''
                        kubectl apply -f k8s/namespace.yaml
                        sed -e "s|IMAGE_A_REMPLACER|$IMAGE:$IMAGE_TAG|" \
                            -e "s|VERSION_A_REMPLACER|$IMAGE_TAG|" \
                            k8s/deployment.yaml | kubectl apply -f -
                        kubectl apply -f k8s/service.yaml
                        kubectl -n $K8S_NAMESPACE rollout status deployment/catalogue --timeout=180s
                        kubectl -n $K8S_NAMESPACE get pods,svc -o wide
                    '''
                }
            }
        }

        stage('10. Test de fumee') {
            steps {
                // 'k3s' = nom du conteneur k3s sur le reseau Docker Compose
                sh '''
                    for i in $(seq 1 20); do
                        if curl -sf http://k3s:30080/actuator/health; then
                            echo ""
                            curl -s http://k3s:30080/api/hello
                            exit 0
                        fi
                        echo "Application pas encore prete... ($i/20)"
                        sleep 5
                    done
                    echo "Echec du test de fumee"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo "Deploiement reussi : ${IMAGE}:${IMAGE_TAG} -> http://localhost:30080/api/produits"
        }
        failure {
            echo 'Le pipeline a echoue : lire les logs de l etape en rouge.'
        }
        always {
            sh 'docker image prune -f || true'
        }
    }
}
