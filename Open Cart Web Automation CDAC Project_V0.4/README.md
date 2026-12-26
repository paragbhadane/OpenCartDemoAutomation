# OpenCart 4.x Playwright Java Automation Framework

Enterprise-grade, data-driven end-to-end test automation framework built with **Playwright (Java)**, **TestNG**, **Maven**, **Apache POI (Excel)**, **Jackson (JSON)**, **Log4j2**, and **ExtentReports 5**, following the **Page Object Model (POM)** design pattern.

Target Application: **OpenCart 4.x** (`http://127.0.0.1:8081/`)

---

## Project Architecture & Folder Structure

```text
TestDemoWebShopAutomation/
├── pom.xml                                  # Maven dependencies & Surefire TestNG configuration
├── testng.xml                               # Complete automation suite (all 17 test classes)
├── README.md
├── docs/
│   ├── TestCaseCoverage.md                  # Full test coverage matrix across 14 modules
│   ├── AutomationExecutionSummary.md        # Verified execution results & counts
│   └── KnownIssuesAndLimitations.md         # Application defects & environment limitations
├── src/main/java/com/opencart/
│   ├── config/ConfigReader.java             # Properties loader with -D JVM system property overrides
│   ├── driver/DriverFactory.java            # Playwright browser factory (Chrome, Chromium, Edge, Firefox, WebKit)
│   ├── driver/DriverManager.java            # ThreadLocal Playwright, Browser, BrowserContext, Page holder
│   ├── elements/Elements.java               # Centralized Playwright interaction wrapper with error handling
│   ├── enums/                               # Immutable application constants (CategoryName, PageRoute, AlertMessage, etc.)
│   ├── exceptions/                          # Custom exception hierarchy (FrameworkException, ElementActionException, etc.)
│   ├── listeners/TestListener.java          # TestNG listener for ExtentReports, Log4j2 & failure screenshots
│   ├── models/                              # ProductItem & TestContext (Cart & Wishlist Map Lists with getters/setters)
│   ├── reports/                             # ReportManager & ExtentManager (ExtentSparkReporter)
│   └── utils/                               # ExcelReader, JsonReader, Log, RandomDataCreator, ScreenshotUtils
└── src/test/
    ├── java/com/opencart/
    │   ├── base/                            # BasePage, BaseTest, PageManager
    │   ├── dataProvider/TestDataProvider.java
    │   ├── pages/                           # 19 OpenCart Page Objects
    │   └── tests/                           # 17 TestNG test classes (Modules 1-14)
    └── resources/
        ├── config/config.properties
        ├── log4j2.xml
        ├── suites/                          # smoke, regression, positive, negative, e2e, crossbrowser XMLs
        └── testdata/                        # OpenCartTestData.xlsx & loginData.json
```

---

## Prerequisites

- **Java**: JDK 17 or higher (verified on JDK 22 targeting Java 17)
- **Maven**: Apache Maven 3.9+
- **Application**: Local OpenCart 4.x running at `http://127.0.0.1:8081/`
- **Playwright Browsers**: Chromium, Firefox, and WebKit installed via Playwright (`mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"`)

---

## Maven Execution Commands

### Compile Only
```bash
mvn clean test-compile
```

### Run Complete Automation Suite (`testng.xml`)
```bash
mvn test
```

### Run Headless or Specific Browser
```bash
mvn test -Dheadless=true
mvn test -Dbrowser=firefox -Dheadless=true
mvn test -Durl=http://127.0.0.1:8081/
```

### Run Dedicated TestNG XML Suites
```bash
mvn test -DsuiteXmlFile=src/test/resources/suites/smoke-suite.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/regression-suite.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/positive-suite.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/negative-suite.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/e2e-suite.xml
mvn test -DsuiteXmlFile=src/test/resources/suites/crossbrowser-suite.xml -Dheadless=true
```

### Run Individual TestNG Groups
```bash
mvn test -Dgroups=smoke
mvn test -Dgroups=critical
mvn test -Dgroups=boundary
mvn test -Dgroups=e2e
```

---

## Reports, Logs & Failure Artifacts

Each run generates a timestamped folder under `reports/Execution_yyyyMMdd_HHmmss/`:
- `ExtentReport.html` — Interactive Extent Spark HTML execution report
- `automation.log` — Log4j2 execution logs
- `screenshots/` — Full-page PNG screenshots captured automatically on test failure
- `Traces/` — Playwright trace `.zip` archives saved automatically on test failure (viewable via `npx playwright show-trace <trace.zip>`)
