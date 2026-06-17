# Mobile Testing Framework

> **Java · Appium · TestNG · Maven · POM · Jenkins · Git · Extent Reports · Jira**

A production-ready mobile test automation framework for Android and iOS applications.

---

## Project Structure

```
MobileTestingFramework/
├── src/
│   ├── main/java/com/mobiletest/
│   │   ├── base/
│   │   │   └── BaseDriver.java          # Appium driver init (Android & iOS)
│   │   ├── constants/
│   │   │   └── AppConstants.java        # Timeouts, paths, test data constants
│   │   ├── enums/
│   │   │   └── Platform.java            # ANDROID / IOS enum
│   │   ├── pages/                       # Page Object Model
│   │   │   ├── BasePage.java            # Reusable Appium helpers
│   │   │   ├── LoginPage.java
│   │   │   ├── HomePage.java
│   │   │   └── ProfilePage.java
│   │   └── utils/
│   │       ├── ConfigReader.java        # Reads config.properties + sys props
│   │       ├── ExtentReportManager.java # Thread-safe HTML reports
│   │       ├── JiraUtils.java           # Auto-creates Jira bugs on failure
│   │       └── ScreenshotUtils.java     # Captures PNG on failure
│   └── test/
│       ├── java/com/mobiletest/
│       │   ├── listeners/
│       │   │   └── TestListener.java    # Wires TestNG → Extent + Jira
│       │   └── tests/
│       │       ├── BaseTest.java        # @BeforeMethod / @AfterMethod
│       │       ├── LoginTest.java       # TC001 – TC006
│       │       ├── HomeTest.java        # TC101 – TC105
│       │       └── ProfileTest.java     # TC201 – TC205
│       └── resources/
│           ├── config.properties        # All runtime config
│           ├── testng.xml               # Smoke + Regression suite
│           ├── testng-regression.xml    # Full regression suite
│           └── log4j2.xml              # Logging config
├── .github/workflows/
│   └── mobile-ci.yml                   # GitHub Actions CI
├── Jenkinsfile                          # Jenkins declarative pipeline
├── pom.xml
└── README.md
```

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Java JDK | 11+ | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Node.js | 18+ | For Appium |
| Appium | 2.x | `npm install -g appium` |
| UiAutomator2 driver | latest | `appium driver install uiautomator2` |
| XCUITest driver | latest | `appium driver install xcuitest` (macOS only) |
| Android SDK | API 30+ | ANDROID_HOME must be set |
| Xcode | 14+ | iOS only, macOS only |

---

## Quick Start

### 1. Clone

```bash
git clone https://github.com/YOUR_USERNAME/MobileTestingFramework.git
cd MobileTestingFramework
```

### 2. Configure

Edit `src/test/resources/config.properties`:

```properties
platform=android
deviceName=emulator-5554
platformVersion=13.0
appPackage=com.example.myapp
appActivity=com.example.myapp.MainActivity

# Optional: Jira auto bug creation
jira.baseUrl=https://your-org.atlassian.net
jira.userEmail=your@email.com
jira.token=YOUR_API_TOKEN
```

### 3. Start Appium

```bash
appium
```

### 4. Start Emulator / Connect Device

```bash
# Android emulator
emulator -avd Pixel_6_API_33

# Verify device is detected
adb devices
```

### 5. Run Tests

```bash
# Smoke tests (Android)
mvn clean test -Pandroid

# Full regression (Android)
mvn clean test -Pandroid -Pregression

# iOS smoke
mvn clean test -Pios -DdeviceName="iPhone 14" -DplatformVersion=16.4

# Override device at runtime
mvn clean test -Dplatform=android -DdeviceName=emulator-5554
```

---

## Running Specific Groups

```bash
# Smoke only
mvn test -Dgroups=smoke

# Regression only
mvn test -Dgroups=regression
```

---

## Extent Reports

HTML reports are generated in `reports/` after each run:

```
reports/
└── Mobile_Test_Report_20240615_143022.html
```

Open in any browser. Shows:
- Pass / Fail / Skip counts
- Device & environment metadata
- Per-test logs and failure screenshots

---

## Jira Integration

When a test fails, `JiraUtils` automatically creates a **Bug** in your Jira project:

- **Summary**: `[Automation] <TestName> failed`
- **Description**: error message + device info + screenshot path
- **Labels**: `automation`, `regression`
- **Priority**: High

Configure in `config.properties` or pass via Jenkins credentials.

---

## Jenkins Setup

1. Create a new **Pipeline** job in Jenkins
2. Point **Script Path** to `Jenkinsfile`
3. Add credentials:
   - `jira-base-url`
   - `jira-user-email`
   - `jira-api-token`
4. Run the pipeline — parameters appear on the build page

---

## GitHub Actions

Push to `main` or `develop` triggers the workflow automatically.  
Add these repository secrets:
- `JIRA_BASE_URL`
- `JIRA_USER_EMAIL`
- `JIRA_API_TOKEN`

---

## Adapting to Your App

1. **Replace locators** in `LoginPage`, `HomePage`, `ProfilePage` with your app's actual accessibility IDs / XPaths
2. **Update** `appPackage` + `appActivity` (Android) or `bundleId` (iOS) in `config.properties`
3. **Set `appPath`** if you want Appium to install the APK/IPA automatically
4. **Add new pages** by extending `BasePage`
5. **Add new tests** by extending `BaseTest`

---

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 11 |
| Mobile Automation | Appium 8.x (UiAutomator2 / XCUITest) |
| Test Framework | TestNG 7.x |
| Build Tool | Maven 3.x |
| Design Pattern | Page Object Model (POM) |
| CI/CD | Jenkins + GitHub Actions |
| Reporting | Extent Reports 5.x |
| Bug Tracking | Jira REST API v3 |
| Logging | Log4j2 |
| API Testing | REST Assured (for Jira integration) |

---

## Author

**Saloni Singh** — QA Automation Engineer  
[LinkedIn](https://linkedin.com/in/salonisingh1309) · [GitHub](https://github.com/SaloniSingh1309)
