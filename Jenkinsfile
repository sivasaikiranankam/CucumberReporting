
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

        stage('Run UI Automation and Generate Reports') {
            steps {
                bat '''
                    "C:\\Program Files\\apache-maven-3.10.3-bin\\apache-maven-3.10.3\\bin\\mvn.cmd" -B clean verify -Dmaven.test.failure.ignore=true -DscreenshotEachStep=true
                '''
            }
        }
    }

    post {
        always {
            script {

                echo 'Publishing JUnit test results...'

                junit(
                    testResults: 'target/surefire-reports/*.xml',
                    allowEmptyResults: true
                )

                echo 'Creating automation report ZIP...'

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
                            Compress-Archive -Path $paths -DestinationPath "output/automation-report.zip" -Force
                        }
                    '''
                }

                echo 'Archiving automation reports...'

                archiveArtifacts(
                    artifacts: 'output/**,target/surefire-reports/**',
                    allowEmptyArchive: true,
                    fingerprint: true
                )

                echo 'Sending build notification email...'

                if (!env.EMAIL_TO?.trim()) {
                    error('EMAIL_TO is not configured in Jenkins Global Environment Variables.')
                }

                emailext(
                    to: "${env.EMAIL_TO}",
                    subject: "${currentBuild.currentResult}: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                    mimeType: 'text/html',
                    attachmentsPattern: 'output/cucumber-html-reports/overview-features.html,output/automation-report.zip',
                    body: """
                        <html>
                        <body>
                            <h2>Cucumber Automation Build: ${currentBuild.currentResult}</h2>

                            <p><b>Job:</b> ${env.JOB_NAME}</p>
                            <p><b>Build:</b> #${env.BUILD_NUMBER}</p>
                            <p><b>Result:</b> ${currentBuild.currentResult}</p>

                            <p>
                                <a href="${env.BUILD_URL}">
                                    Open Jenkins Build
                                </a>
                            </p>

                            <p>
                                <a href="${env.BUILD_URL}artifact/output/cucumber-html-reports/overview-features.html">
                                    Open Cucumber HTML Dashboard
                                </a>
                            </p>

                            <h3>Attached Reports</h3>
                            <ul>
                                <li>Cucumber HTML Overview Report</li>
                                <li>Automation Report ZIP containing HTML reports, JSON reports and screenshots</li>
                            </ul>

                            <p>Thank you.</p>
                        </body>
                        </html>
                    """
                )
            }
        }
    }
}
