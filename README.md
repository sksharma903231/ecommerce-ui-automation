# E-Commerce UI Automation — Decathlon India

[![Decathlon India UI automation](https://github.com/sksharma903231/ecommerce-ui-automation/actions/workflows/selenium-tests.yml/badge.svg)](https://github.com/sksharma903231/ecommerce-ui-automation/actions/workflows/selenium-tests.yml)

Java and Selenium WebDriver Page Object Model (POM) test suite covering product-discovery workflows on [Decathlon India](https://www.decathlon.in/).

## Tech Stack

- Java 21, Selenium WebDriver 4, TestNG, Maven
- ExtentReports (HTML report + failure screenshots)
- GitHub Actions (headless Chrome CI)

## Scenarios Covered

- Keyword search, mixed-case / partial query variations (`@DataProvider`), and no-results handling
- Brand filtering (Adidas) and gender filtering + filter reset (Men)
- Category navigation (`Men -> Running Shoes`), product detail page verification, browser back/refresh/forward, and price low-to-high sorting

## Project Structure

```text
src/main/java/com/sksharma/automation/
├── applications/decathlon/   # Decathlon locators and Home/Search/Product page objects
├── config/                   # config.properties reader with -D overrides
├── driver/                   # ThreadLocal ChromeDriver setup (headed & headless)
├── factory/                  # Reusable Selenium wait and interaction helpers
└── pages/                    # Shared BasePage

src/test/java/com/sksharma/automation/
├── dataproviders/            # TestNG search query data provider
├── listeners/                # ExtentReports + failure screenshot listener
├── reporting/                # Thread-local ExtentTest logger
├── reports/                  # ExtentReports initialization & file output
└── tests/decathlon/          # DecathlonSearchTest & BaseTest
```

## Run Tests

```bash
# Headed Chrome
mvn test

# Headless Chrome
mvn test -Dheadless=true

# Run a single TestNG group (search, filters, sorting, product, navigation)
mvn test -Dgroups=search -Dheadless=true
```

## Reports

- HTML report: `reports/ExtentReport-<timestamp>.html`
- Failure screenshots: `reports/screenshots/`
- Latest CI report: [View GitHub Pages Report](https://sksharma903231.github.io/ecommerce-ui-automation/)

*Note: Tests run against the live Decathlon India storefront for automation practice, so inventory or markup changes on the live site can affect runs.*
