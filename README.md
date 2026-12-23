# Cucumber Start — Selenium + Cucumber Reporting

## Requirements
- JDK 21
- Maven 3.9+
- Google Chrome or Microsoft Edge
- Jenkins Email Extension plugin and SMTP configuration for pipeline email

## Run locally
From the folder containing `pom.xml`:

```powershell
mvn clean verify
```

Screenshots are captured after every Gherkin step by default. Disable them with:

```powershell
mvn clean verify -DscreenshotEachStep=false
```

Other options:

```powershell
mvn clean verify -DslowMo=1500
mvn clean verify -DslowMo=0
mvn clean verify -Dbrowser=edge
mvn clean verify -Dheadless=true
```

## Output folder

```text
output/
├── screenshots/                 # PNG after each step and final failure screenshot
├── cucumber-reports/
│   ├── cucumber.json             # Raw results with screenshot attachments
│   └── cucumber.html             # Cucumber HTML report
└── cucumber-html-reports/
    └── overview-features.html    # Graphical Masterthought dashboard
```

Open `output/cucumber-html-reports/overview-features.html` in a browser.

## Jenkins email
The included Jenkinsfile targets a Windows Jenkins agent. It runs Maven with
`-Dmaven.test.failure.ignore=true` so Maven can complete the verify/report phase
even when scenarios fail. Jenkins then publishes Surefire XML results (failed
tests mark the build UNSTABLE), archives `output/`, creates
`output/automation-report.zip`, and emails the HTML dashboard plus ZIP bundle.

Before running the pipeline:
- Install Jenkins Email Extension Plugin (`email-ext`).
- Configure SMTP under Manage Jenkins → System → Extended E-mail Notification.
- Configure default recipients, or replace `$DEFAULT_RECIPIENTS` in the Jenkinsfile.
- Ensure the Jenkins agent has Java 21, Maven, Chrome/Edge and PowerShell.
- Retain your existing checkout and agent settings if your Jenkins job already has them.
