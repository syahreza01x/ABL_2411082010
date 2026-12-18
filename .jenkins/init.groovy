import hudson.security.HudsonPrivateSecurityRealm
import hudson.security.FullControlOnceLoggedInAuthorizationStrategy
import jenkins.model.Jenkins
import jenkins.model.JenkinsLocationConfiguration
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
import com.coravy.hudson.plugins.github.GithubProjectProperty

import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions

Jenkins j = Jenkins.get()
if (j.securityRealm == hudson.security.SecurityRealm.NO_AUTHENTICATION) {
    def realm = new HudsonPrivateSecurityRealm(false)
    def password = UUID.randomUUID().toString().replace('-', '')
    def file = j.rootDir.toPath().resolve('secrets/initialAdminPassword')
    Files.createDirectories(file.parent)
    Files.createFile(file, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString('rw-------')))
    Files.writeString(file, password)
    realm.createAccount('admin', password)
    j.securityRealm = realm
    def auth = new FullControlOnceLoggedInAuthorizationStrategy()
    auth.allowAnonymousRead = false
    j.authorizationStrategy = auth
    j.slaveAgentPort = -1
    j.crumbIssuer = new hudson.security.csrf.DefaultCrumbIssuer(false)
    j.numExecutors = 1
    j.save()
    def location = JenkinsLocationConfiguration.get()
    location.url = 'http://localhost:8090/'
    location.save()
}

def job = j.getItem('ABL-Eureka-CI')
if (job == null) {
    job = j.createProject(WorkflowJob, 'ABL-Eureka-CI')
    job.addProperty(new GithubProjectProperty('https://github.com/syahreza01x/ABL_2411082010/'))
    job.definition = new CpsFlowDefinition('''pipeline {
    agent any
    options { disableConcurrentBuilds(); buildDiscarder(logRotator(numToKeepStr: '5')) }
    triggers { pollSCM('H/5 * * * *') }
    stages {
        stage('Checkout GitHub') {
            steps {
                git branch: 'main', url: 'https://github.com/syahreza01x/ABL_2411082010.git'
            }
        }
        stage('Build & Test') {
            steps {
                dir('eureka') {
                    sh 'mvn -B -ntp -DargLine=-Xmx384m clean package'
                }
            }
            post {
                always { junit 'eureka/target/surefire-reports/*.xml' }
                success { archiveArtifacts artifacts: 'eureka/target/*.jar', fingerprint: true }
            }
        }
    }
}''', true)
    job.save()
    job.scheduleBuild2(5)
} else if (job.definition instanceof CpsFlowDefinition && job.definition.script.contains("credentialsId: 'abl-github', ")) {
    job.definition = new CpsFlowDefinition(job.definition.script.replace("credentialsId: 'abl-github', ", ''), job.definition.sandbox)
    job.save()
    job.scheduleBuild2(5)
}
