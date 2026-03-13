# Enuygun QA Automation Case Study ✈️

Welcome to the **Enuygun QA Automation Engineer** technical assessment project. This repository contains a comprehensive automated testing framework designed to verify the core functionalities of [enuygun.com](https://www.enuygun.com/) flight search and booking system.

## 🚀 Project Overview

The mission was to develop automated tests that cover critical user journeys, including flight search, filtering, price sorting, booking flow, and data analysis.

### Key Features
*   **Framework:** Java 17 + Selenium WebDriver + TestNG + Maven.
*   **Design Pattern:** Page Object Model (POM) for maintainability and readability.
*   **Data-Driven Testing (DDT):** All test scenarios are parameterized using JSON data files.
*   **Reporting:**
    *   **Allure Report:** Detailed test execution reports with screenshots on failure.
    *   **Custom HTML Report:** Visual data analysis (Price graphs, Heatmaps) for "Case 4".
*   **Logging:** Professional logging with SLF4J + Logback (Console & File).
*   **CI/CD:** GitHub Actions workflow for automated testing on push.
*   **Robustness:**
    *   Self-healing locator strategies.
    *   Smart waits & Scroll mechanisms for lazy-loading elements.
    *   Cross-browser support (Chrome, Firefox).

---

## 🛠️ Technology Stack

| Technology | Usage |
| :--- | :--- |
| **Java 17** | Programming Language |
| **Selenium 4** | Web Browser Automation |
| **TestNG** | Test Runner & Assertions |
| **Maven** | Dependency Management |
| **Allure** | Test Reporting |
| **Jackson** | JSON Data Parsing |
| **Logback** | Logging Framework |
| **OpenCSV** | CSV File Operations |
| **Chart.js** | Visual Reporting (HTML) |

---

## 📂 Project Structure

```
src
├── main
│   ├── java
│   │   └── org.example
│   │       ├── drivers       # WebDriver Factory (Singleton/ThreadLocal)
│   │       ├── pages         # Page Object Classes (HomePage, FlightListPage)
│   │       └── utils         # Utilities (JsonDataReader, ReportGenerator, ConfigReader)
│   └── resources
│       ├── config.properties # Configuration (URL, Browser, Timeouts)
│       └── logback.xml       # Logging Configuration
└── test
    ├── java
    │   └── org.example
    │       ├── base          # BaseTest (Setup/Teardown, Screenshots)
    │       └── tests         # Test Classes (Case 1, 2, 3, 4)
    └── resources
        ├── testdata          # JSON Data Files for DDT
        └── testng.xml        # Test Suite Configuration
```

---

## 🧪 Test Scenarios (Cases)

### Case 1: Basic Flight Search and Time Filter 🔍
*   **Goal:** Verify flight search functionality and departure time filtering.
*   **Steps:** Search Istanbul-Ankara -> Filter 10:00-18:00 -> Verify results.
*   **Validation:** Checks if all displayed flights are within the time range.

### Case 2: Price Sorting for Turkish Airlines 💰
*   **Goal:** Validate filtering by airline and price sorting.
*   **Steps:** Filter by Turkish Airlines (TK) -> Verify Price Sorting.
*   **Validation:** Ensures only TK flights are shown and prices are ascending.

### Case 3: Critical Path Testing (Booking Flow) 🛒
*   **Goal:** Verify the end-to-step user journey from search to payment page.
*   **Steps:** Select Departure Flight -> Select Package (Extra Fly) -> Select Return Flight -> Select Package -> Verify Navigation.
*   **Validation:** Confirms successful navigation to the "Passenger Details/Payment" page.

### Case 4: Analysis and Categorization 📊
*   **Goal:** Extract data and perform business analysis.
*   **Steps:** Search Flights -> Extract Data (Price, Time, Airline) -> Save to CSV -> Generate Report.
*   **Output:** Generates `flight_report_....html` containing:
    *   **Most Cost-Effective Flight**
    *   **Price Statistics by Airline** (Min/Max/Avg Graph)
    *   **Price Heatmap** by Time Slots

---

## ⚙️ How to Run

### Prerequisites
*   Java JDK 17+
*   Maven 3.x
*   Chrome or Firefox Browser

### 1. Clone the Repository
```bash
git clone https://github.com/vyesilyu/ENUYGUN-CASE-STUDY.git
cd ENUYGUN-CASE-STUDY
```

### 2. Run All Tests
Execute the following command to run the full regression suite:
```bash
mvn clean test
```

### 3. Run on Specific Browser
You can override the browser setting (default: chrome):
```bash
mvn clean test -Dbrowser=firefox
```

---

## 📈 Reporting

### View Allure Report
After test execution, generate and serve the Allure report:
```bash
mvn allure:serve
```
*This will open a local web server displaying detailed test results, steps, and screenshots of failures.*

### View Analysis Report (Case 4)
Check the project root directory for:
*   `flights_analysis_YYYY-MM-DD_TIMESTAMP.csv` (Raw Data)
*   `flight_report_YYYY-MM-DD_TIMESTAMP.html` (Visual Graph Report)

---

## 🤖 CI/CD (GitHub Actions)

This project includes a `.github/workflows/maven.yml` file.
*   Triggers on every `push` to `main`.
*   Sets up Java 17 & Chrome.
*   Runs tests headless.
*   Generates and uploads Allure Report as an artifact.

---

## 📝 Contact

**QA Automation Engineer Candidate**
**Vahap Ömer Yeşilyurt**
*   📧 yesilyurtvahapomer@gmail.com
*   🔗 [LinkedIn](https://www.linkedin.com/in/vahap-ömer-yeşilyurt)

---
*Happy Testing!* 🚀
