# Playwright Java Automation Framework

This repository serves as a production-ready template and technical reference for building scalable test automation using **Playwright (Java)**. Designed with modularity, maintainability, and clean architecture in mind, it is structured to support parallel execution and complex data-driven testing.

This `README` is structured to help you understand the architecture, making it an excellent resource for **interview preparation** or jumping into a new project.

---

## 🛠 Tech Stack & Architecture
- **Core Engine:** [Playwright for Java](https://playwright.dev/java/) - Fast, reliable web testing
- **Language:** Java 17/21
- **Test Runner & Assertions:** [TestNG](https://testng.org/)
- **Data-Driven Framework:** Jackson (JSON processing)
- **Reporting:** [ExtentReports 5](https://www.extentreports.com/)
- **Build Tool:** Maven

### Key Design Patterns Used
1. **Page Object Model (POM):** UI operations and Locators are decoupled from test assertions, promoting high reusability.
2. **Factory Pattern:** Abstracted browser capability and type launching logic dynamically handled via `BrowserFactory`.
3. **ThreadLocal Pattern:** Used to store Playwright instances natively per thread (`Playwright`, `BrowserContext`, `Page`). This inherently makes the entire framework completely thread-safe for parallel test execution.
4. **Singleton Pattern:** Used in `ExtentManager` to ensure only one instance of the central test report is created.
5. **Data-Driven Pattern:** Externalized test payloads kept in JSON arrays, resolved dynamically into the test execution via TestNG `@DataProvider` leveraging Reflection (`Method`).

---

## 📂 Framework Structure
```plaintext
playwright-base-framework/
├── src/
│   ├── main/
│   │   ├── java/com/framework/
│   │   │   ├── core/
│   │   │   │   ├── BasePage.java            # ThreadLocal Playwright setup, explicit waits, and centralized UI event wrappers
│   │   │   │   └── BrowserFactory.java      # Dynamic launcher mapping browsers independently from pages
│   │   │   └── utils/
│   │   │       ├── ConfigReader.java        # Parses environment overrides via CLI or Properties files
│   │   │       ├── ExtentManager.java       # Singleton setup for ExtentReports
│   │   │       ├── JsonReader.java          # Utility to parse JSON test payloads into Maps
│   │   │       └── TestDataProvider.java    # Standardized TestNG Data Provider mapping JSON Arrays to @Tests
│   │   └── resources/
│   │       ├── config.properties            # Core environment properties (SIT, UAT, PROD, URLs)
│   │       └── log4j2.xml                   # Console and File Logging Strategy
│   └── test/
│       ├── java/com/framework/
│       │   ├── core/
│       │   │   └── BaseTest.java            # Setup/Teardown hooks injecting configs into the engine
│       │   ├── listeners/
│       │   │   ├── RetryAnalyzer.java       # Flaky test handlers
│       │   │   └── TestListener.java        # ExtentReport integration and Screenshot capturing mechanism
│       │   ├── pages/
│       │   │   └── LoginPage.java           # Sample page object implementation extending BasePage
│       │   └── tests/
│       │       └── LoginTest.java           # Actual automated scripts connecting pages, test data, and assertions
│       └── resources/testdata/
│           └── LoginTestData.json           # Method-mapped data payloads
├── pom.xml                                  # Project dependencies and Maven configurations
└── testng.xml                               # Execution driver configured for parallel test runs
```

---

## 🧩 Deep Dive into Core Components

### 1. Robust Configuration & Environment Management (`ConfigReader` & `config.properties`)
Tests must shift elegantly across boundaries (Local, SIT, UAT) without code changes.
- **`config.properties`**: Stores base `url` strings per environment (e.g. `sit.url`, `uat.url`) and default test orientations (`browser`, `headless`).
- **`ConfigReader.java`**: Resolves properties logically using an inherited priority system. It first parses System `.getProperty()` looking for CLI injection, and otherwise seamlessly falls back to values defined within `config.properties`.

### 2. The Core Infrastructure (`BrowserFactory`, `BasePage` & `BaseTest`)
- **`BrowserFactory.java`**: Abstracts the actual Playwright browser compilation, isolating the messy `switch` logic away from Page Objects entirely.
- **`BasePage.java`**: The absolute engine of the framework. It hooks the browser setup via `ThreadLocal` storage, preventing thread clashes when TestNG runs in parallel. It also acts as the central wrapper class. Page objects extend `BasePage` relying fundamentally on its `waitForElementVisible`, `clickElement`, and `enterText` to enforce standardization globally. 
- **`BaseTest.java`**: Automates browser initialization pulling targeted inputs sequentially from the `ConfigReader`.

### 3. Intelligent Data-Driven Testing
We decouple logic from test data seamlessly utilizing a highly dynamic architecture:
- Data is stored in `.json` files mapped by the test class name (e.g., `LoginTestData.json`).
- Inside the JSON, payloads are arrays of objects containing a `"testCaseId"` tag.
- In **`TestDataProvider.java`**, Java's Reflection Library (`Method`) inspects the current running test's method name, calculates the corresponding JSON file, and utilizes **`JsonReader.java`** to filter and funnel only the matching `testCaseId` data payload dynamically down into the test method as an injected `Map`.

### 4. Smart Listeners & Reporting
- **`TestListener.java`**: Binds onto TestNG executions. Every time a test starts, it opens an entry in `ExtentReports`. Crucially, if a test asserts as a failure, it calls Playwright natively to snap a **Base64 Full-Page Screenshot**, injecting it directly into the HTML report for visual forensics.

---

## 🚀 Execution & CI/CD Guide

The dynamic property reader makes executing through Jenkins, GitHub actions, or Shell scripts natively powerful because it allows command line argument `-D` overrides to dominate existing setups.

1. **Clean & Compile**: 
   ```bash
   mvn clean test-compile
   ```

2. **Execute Locally (Uses properties natively)**:
   ```bash
   mvn clean test
   ```

3. **Execute Dynamically (Jenkins CLI Injection)**:
   *Override specific profiles, environments, and setups dynamically!*
   ```bash
   mvn clean test -Denv=uat -DdefaultBrowser=firefox -Dheadless=true
   ```

   *You can even override specific properties entirely, bypassing the `config.properties` file completely (useful for dynamic CI/CD environments like testing against ephemeral PR branches):*
   ```bash
   mvn clean test -Denv=sit -Dsit.url=https://pr-102.saucedemo.com
   ```

4. **Check Test Reports**:  
   Navigate to `/reports/ExtentReport.html` after a run to view gorgeous, detailed, native metrics showing Pass/Fail/Skipped distributions alongside failure screenshots.
