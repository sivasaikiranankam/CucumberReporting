```groovy
pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Check Java and Maven') {
            steps {
                bat '''
                    echo Checking Java
                    java -version

                    echo Checking Maven
                    "C:\\Program Files\\apache-maven-3.10.3-bin\\apache-maven-3.10.3\\bin\\mvn.cmd" -version
                '''
            }
        }

        stage('Run UI automation and generate reports') {
            steps {
                // Run Maven using its full installation path.
                bat '''
                    "C:\\Program Files\\apache-maven-3.10.3-bin\\apache-maven-3.10.3\\bin\\mvn.cmd" -B clean verify -Dmaven.test.failure.ignore=true -DscreenshotEachStep=true
                '''
            }
        }
    }

    post {
        always {
            script {
                // Publish JUnit test results.
                junit testResults: 'target/surefire-reports/*.xml',
                      allowEmptyResults: true

                // Create ZIP containing reports and screenshots.
                if (fileExists('output')) {
                    powershell '''
                        if (Test-Path "output/automation-report.zip") {
                            Remove-Item "output/automation-report.zip" -Force
                        }

                        $paths = @(
                            "output/cucumber-html-reports",
                            "output/cucumber-reports",
                            "output/screenshots"
                        ) | Where-Object { Test-Path $_ }

                        if ($paths.Count -gt 0) {
                            Compress-Archive -Path $paths `
                                -DestinationPath "output/automation-report.zip" -Force
                        }
                    '''
                }

                // Archive reports and test results.
                archiveArtifacts artifacts: 'output/**,target/surefire-reports/**',
                                 allowEmptyArchive: true,
                                 fingerprint: true

                // Send email with reports.
                emailext(
                    to: '$DEFAULT_RECIPIENTS',
                    subject: "${currentBuild.currentResult}: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                    mimeType: 'text/html',
                    attachmentsPattern: 'output/cucumber-html-reports/overview-features.html,output/automation-report.zip',
                    body: """
                        <h2>Cucumber Automation Build: ${currentBuild.currentResult}</h2>
                        <p><b>Job:</b> ${env.JOB_NAME}</p>
                        <p><b>Build:</b> #${env.BUILD_NUMBER}</p>
                        <p><b>Result:</b> ${currentBuild.currentResult}</p>
                        <p><a href="${env.BUILD_URL}">Open Jenkins build</a></p>
                        <p>
                            <a href="${env.BUILD_URL}artifact/output/cucumber-html-reports/overview-features.html">
                                Open Cucumber HTML dashboard
                            </a>
                        </p>
                        <ul>
                            <li>overview-features.html — graphical report</li>
                            <li>automation-report.zip — HTML/JSON reports and screenshots</li>
                        </ul>
                    """
                )
            }
        }
    }
}
```