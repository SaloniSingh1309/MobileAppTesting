pipeline {
    agent any

    // ── Parameters (set from Jenkins UI or trigger) ───────────────────────
    parameters {
        choice(name: 'PLATFORM',
               choices: ['android', 'ios'],
               description: 'Target mobile platform')
        string(name: 'DEVICE_NAME',
               defaultValue: 'emulator-5554',
               description: 'Emulator/device name or UDID')
        string(name: 'PLATFORM_VERSION',
               defaultValue: '13.0',
               description: 'OS version')
        string(name: 'APP_PATH',
               defaultValue: '',
               description: 'Absolute path to .apk / .ipa (leave blank to use installed app)')
        choice(name: 'TEST_SUITE',
               choices: ['testng.xml', 'testng-regression.xml'],
               description: 'TestNG suite to run')
    }

    // ── Environment variables ─────────────────────────────────────────────
    environment {
        APPIUM_SERVER   = 'http://127.0.0.1:4723'
        REPORTS_DIR     = "${WORKSPACE}/reports"
        SCREENSHOTS_DIR = "${WORKSPACE}/screenshots"
        JIRA_BASE_URL   = credentials('jira-base-url')    // Jenkins secret text
        JIRA_USER_EMAIL = credentials('jira-user-email')  // Jenkins secret text
        JIRA_TOKEN      = credentials('jira-api-token')   // Jenkins secret text
    }

    // ── Pipeline options ──────────────────────────────────────────────────
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 60, unit: 'MINUTES')
        timestamps()
    }

    stages {

        // ── 1. Checkout ───────────────────────────────────────────────────
        stage('Checkout') {
            steps {
                echo "Checking out branch: ${GIT_BRANCH}"
                checkout scm
            }
        }

        // ── 2. Verify tools ───────────────────────────────────────────────
        stage('Verify Environment') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'adb devices'
                sh 'appium --version || true'
            }
        }

        // ── 3. Start Appium (if not already running) ──────────────────────
        stage('Start Appium Server') {
            steps {
                sh '''
                    if ! pgrep -f "appium" > /dev/null; then
                        nohup appium --log appium.log --log-level info &
                        sleep 5
                        echo "Appium server started"
                    else
                        echo "Appium already running"
                    fi
                '''
            }
        }

        // ── 4. Run Tests ──────────────────────────────────────────────────
        stage('Run Mobile Tests') {
            steps {
                echo "Running ${params.TEST_SUITE} on ${params.PLATFORM} | ${params.DEVICE_NAME}"
                sh """
                    mvn clean test \\
                        -Dplatform=${params.PLATFORM} \\
                        -DdeviceName="${params.DEVICE_NAME}" \\
                        -DplatformVersion=${params.PLATFORM_VERSION} \\
                        -DappPath="${params.APP_PATH}" \\
                        -DappiumServer=${APPIUM_SERVER} \\
                        -Djira.baseUrl=${JIRA_BASE_URL} \\
                        -Djira.userEmail=${JIRA_USER_EMAIL} \\
                        -Djira.token=${JIRA_TOKEN} \\
                        -DsuiteXmlFile=src/test/resources/${params.TEST_SUITE} \\
                        -Dmaven.test.failure.ignore=false
                """
            }
        }

    }

    // ── Post-build actions ────────────────────────────────────────────────
    post {

        always {
            echo "Archiving test artifacts ..."

            // Archive HTML report
            archiveArtifacts artifacts: 'reports/*.html', allowEmptyArchive: true
            // Archive screenshots
            archiveArtifacts artifacts: 'screenshots/*.png', allowEmptyArchive: true
            // Archive log
            archiveArtifacts artifacts: 'logs/*.log', allowEmptyArchive: true

            // Publish TestNG results
            step([$class: 'Publisher',
                  reportFilenamePattern: '**/target/surefire-reports/testng-results.xml'])
        }

        success {
            echo "✅ All tests passed!"
            // Notify Slack / email here if needed
        }

        failure {
            echo "❌ Tests failed — check Extent Report and Jira for details."
        }

        unstable {
            echo "⚠️ Some tests were skipped or unstable."
        }

        cleanup {
            sh 'pkill -f appium || true'
            echo "Appium server stopped."
        }
    }
}
