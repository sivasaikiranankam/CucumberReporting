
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
                            Compress-Archive -Path $paths `
                                -DestinationPath "output/automation-report.zip" -Force

                            Write-Host "Automation ZIP created successfully."
                        }
                        else {
                            Write-Host "WARNING: No report folders found."
                        }
                    '''
                }
                else {
                    echo 'WARNING: Output folder does not exist.'
                }

                echo 'Checking ZIP attachment...'

                powershell '''
                    if (Test-Path "output/automation-report.zip") {
                        Write-Host "ZIP file exists."
                        Get-Item "output/automation-report.zip" |
                            Select-Object Name, Length
                    }
                    else {
                        Write-Host "WARNING: ZIP file was not created."
                    }
                '''

                echo 'Archiving automation reports...'

                archiveArtifacts(
                    artifacts: 'output/**,target/surefire-reports/**',
                    allowEmptyArchive: true,
                    fingerprint: true
                )

                echo 'Sending build notification email...'

                emailext(
                    to: '$DEFAULT_RECIPIENTS',
                    subject: "Cucumber Automation - Build ${currentBuild.currentResult}",
                    mimeType: 'text/html',

                    attachmentsPattern: 'output/automation-report.zip',

                    body: """
                        <html>
                        <body>
                            <h2>Cucumber Automation Build Notification</h2>

                            <p><b>Project:</b> ${env.JOB_NAME}</p>
                            <p><b>Build Number:</b> ${env.BUILD_NUMBER}</p>
                            <p><b>Build Status:</b> ${currentBuild.currentResult}</p>

                            <p>
                                <b>Build URL:</b>
                                <a href="${env.BUILD_URL}">
                                    ${env.BUILD_URL}
                                </a>
                            </p>

                            <p>
                                <a href="${env.BUILD_URL}artifact/output/cucumber-html-reports/overview-features.html">
                                    Open Cucumber HTML Dashboard
                                </a>
                            </p>

                            <h3>Attached Report</h3>
                            <ul>
                                <li>automation-report.zip</li>
                                <li>Contains Cucumber HTML reports, JSON reports and screenshots.</li>
                            </ul>

                            <p>Regards,<br/>Jenkins Automation</p>
                        </body>
                        </html>
                    """
                )
            }
        }
    }
}
