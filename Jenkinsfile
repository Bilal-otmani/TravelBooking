pipeline {
  agent any
  options { timestamps(); disableConcurrentBuilds() }
  environment {
    AWS_REGION = credentials('aws-region')
    ECR_REGISTRY = credentials('ecr-registry')
    IMAGE_TAG = "${BUILD_NUMBER}"
    SERVICES = 'discovery-server config-server api-gateway user-service search-service booking-service payment-service notification-service'
  }
  stages {
    stage('1. Checkout') { steps { checkout scm } }
    stage('2. Validate toolchain') { steps { sh 'java -version && node --version && docker --version && helm version --short' } }
    stage('3. Install frontend dependencies') { steps { dir('frontend') { sh 'npm ci' } } }
    stage('4. Frontend tests') { steps { dir('frontend') { sh 'npm run test:ci' } } }
    stage('5. Frontend production build') { steps { dir('frontend') { sh 'npm run build' } } }
    stage('6. Backend tests') { steps { sh 'mvn -B -ntp test' } }
    stage('7. Package backend services') { steps { sh 'mvn -B -ntp -DskipTests package' } }
    stage('8. Build container images') { steps {
      sh '''
        docker build -f frontend/Dockerfile -t ${ECR_REGISTRY}/travelbooking/frontend:${IMAGE_TAG} frontend
        for service in ${SERVICES}; do
          docker build --build-arg MODULE=$service -t ${ECR_REGISTRY}/travelbooking/$service:${IMAGE_TAG} .
        done
      '''
    } }
    stage('9. Trivy image scan') { steps { sh 'for service in ${SERVICES}; do trivy image --exit-code 1 --severity HIGH,CRITICAL ${ECR_REGISTRY}/travelbooking/$service:${IMAGE_TAG}; done' } }
    stage('10. ECR login') { steps { sh 'aws ecr get-login-password --region $AWS_REGION | docker login --username AWS --password-stdin $ECR_REGISTRY' } }
    stage('11. Push images') { steps { sh 'for service in ${SERVICES}; do docker push ${ECR_REGISTRY}/travelbooking/$service:${IMAGE_TAG}; done; docker push ${ECR_REGISTRY}/travelbooking/frontend:${IMAGE_TAG}' } }
    stage('12. Helm lint and package') { steps { sh 'helm lint helm/travelbooking && helm package helm/travelbooking' } }
    stage('13. Configure EKS access') { steps { sh 'aws eks update-kubeconfig --region $AWS_REGION --name $EKS_CLUSTER_NAME' } }
    stage('14. Deploy') { steps { sh 'helm upgrade --install travelbooking helm/travelbooking --namespace travelbooking --create-namespace --set global.imageRegistry=$ECR_REGISTRY/travelbooking --set global.imageTag=$IMAGE_TAG --wait --timeout 10m' } }
  }
  post {
    always { archiveArtifacts artifacts: 'frontend/dist/**,helm/*.tgz', allowEmptyArchive: true }
    failure { echo 'Pipeline failed. Review the stage logs before promoting a release.' }
  }
}
