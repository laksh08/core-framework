pipeline {
    agent any

    tools {
        jdk 'jdk-25'
        maven 'maven-3.9.9'
    }

    environment {
        JAVA_HOME = "${tool 'jdk-25'}"
        MAVEN_OPTS = '-Xmx2g'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh './mvnw clean verify -Denforcer.skip=true'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                    junit '**/target/failsafe-reports/*.xml'
                    publishHTML(target: [
                        reportDir: 'common.core/target/site/jacoco',
                        reportFiles: 'index.html',
                        reportName: 'JaCoCo Report'
                    ])
                }
            }
        }

        stage('Security') {
            steps {
                sh './mvnw -Psecurity org.owasp:dependency-check-maven:check -Denforcer.skip=true -Denterprise.quality.skip=true'
            }
        }

        stage('SBOM') {
            steps {
                sh './mvnw -Psbom org.cyclonedx:cyclonedx-maven-plugin:makeAggregateBom -Denforcer.skip=true -DskipTests'
                archiveArtifacts artifacts: 'target/bom.json', fingerprint: true
            }
        }

        stage('SonarQube') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh './mvnw sonar:sonar -Denforcer.skip=true'
                }
            }
        }

        stage('Docker') {
            steps {
                sh 'docker compose -f docker/docker-compose.yml build'
            }
        }
    }

    post {
        success {
            echo 'Enterprise Framework 1.0 pipeline succeeded'
        }
        failure {
            echo 'Pipeline failed — see stage logs'
        }
    }
}
