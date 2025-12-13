# E-commerce REST API Test Automation Framework

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-2C3E50?style=for-the-badge&logo=testing-library&logoColor=white)
![RestAssured](https://img.shields.io/badge/REST--Assured-000000?style=for-the-badge&logo=rest-assured&logoColor=white)
![Allure](https://img.shields.io/badge/Allure-2C3E50?style=for-the-badge&logo=allure-framework&logoColor=white)

## 1. Overview

This repository contains a robust, enterprise-grade test automation framework for a headless E-commerce REST API. It is designed to validate the functionality, reliability, and integrity of the API endpoints, ensuring that the backend services perform as expected.

The framework is built using Java and leverages industry-standard tools like Maven, TestNG, and REST Assured to create clear, maintainable, and scalable automated tests.

## 2. Features

-   **End-to-End API Testing**: Covers all major functionalities of the e-commerce API, from authentication to order processing.
-   **Schema Validation**: Ensures API responses adhere to the defined contracts, preventing breaking changes.
-   **Data-Driven Testing**: Uses TestNG's `DataProvider` to run the same test with multiple data sets.
-   **Detailed & Interactive Reporting**: Integrates with the Allure Framework to generate beautiful, interactive, and comprehensive test reports.
-   **CI/CD Ready**: Built with Maven, allowing for easy integration into any continuous integration pipeline (e.g., Jenkins, GitHub Actions).
-   **Parallel Execution**: Configured to run tests in parallel, significantly reducing execution time.
-   **Automatic Retries**: Automatically retries failed tests to reduce false positives from flaky tests.
-   **Smart Logging**: Automatically attaches request/response logs to the Allure report on test failure.

## 3. Tech Stack

| Component           | Technology                               |
| ------------------- | ---------------------------------------- |
| **Language**        | `Java 11`                                |
| **Build Tool**      | `Apache Maven`                           |
| **Testing Framework** | `TestNG`                                 |
| **API Automation**  | `REST Assured`                           |
| **Test Reporting**  | `Allure Framework`                       |
| **Assertions**      | `AssertJ`                                |
| **Data Generation** | `JavaFaker`                              |
| **JSON Processing** | `Jackson`                                |
| **Utilities**       | `Lombok`                                 |

## 4. Prerequisites

To run this project, you will need the following installed on your machine:

-   **Java Development Kit (JDK) 11** or higher.
-   **Apache Maven**.

## 5. Getting Started

Follow these steps to get the project up and running on your local machine.

**1. Clone the Repository**
```sh
git clone https://github.com/Mostafa-Wael-Elsahity/API-Automation-Testing-for-Boom-s-Black-Market-Ecommerce-REST-API-.git
```

**2. Navigate to the Project Directory**
```sh
cd API-Automation-Testing-for-Boom-s-Black-Market-Ecommerce-REST-API-
```

**3. Build the Project and Install Dependencies**
```sh
mvn clean install
```
This command will download all the required dependencies defined in the `pom.xml` and build the project.

## 6. How to Run Tests

You can run the tests using either Maven or your IDE.

### Running from the Command Line

To execute a specific test suite, run one of the following Maven commands from the root of the project:

-   **Run all tests:**
    ```sh
    mvn clean test
    ```
-   **Run the smoke test suite:**
    ```sh
    mvn clean test -Dsurefire.suiteXmlFiles=smoke-suite.xml
    ```
-   **Run the regression test suite:**
    ```sh
    mvn clean test -Dsurefire.suiteXmlFiles=regression-suite.xml
    ```
-   **Run the sanity test suite:**
    ```sh
    mvn clean test -Dsurefire.suiteXmlFiles=sanity-suite.xml
    ```

### Running from the IDE

You can also run the tests directly from your IDE by right-clicking on a test class or a TestNG XML file and selecting "Run".

## 7. Viewing Test Reports

After the test execution is complete, you can generate and view the Allure test report.

Run the following command:
```sh
mvn allure:serve
```
This will generate the report and open it in your default web browser, providing a detailed, interactive dashboard of the test results.

## 8. Project Structure

```
.
├── src
│   ├── main
│   │   └── java      # Main application code (if any)
│   └── test
│       └── java      # All test-related code
│           ├── org/example
│           │   ├── base        # BaseTest class with common setup/teardown
│           │   ├── clients     # API client classes
│           │   ├── context     # TestContext for sharing data between steps
│           │   ├── data_providers # TestNG data providers
│           │   ├── listeners   # TestNG listeners (RetryAnalyzer, TestListener)
│           │   ├── POJOs       # POJOs for request/response bodies
│           │   └── test_layer  # TestNG test classes
├── .gitignore
├── pom.xml           # Maven Project Object Model
├── README.md         # Project documentation
├── regression-suite.xml # TestNG suite for regression tests
├── sanity-suite.xml  # TestNG suite for sanity tests
└── smoke-suite.xml   # TestNG suite for smoke tests
```

## 9. Contributing

Contributions are welcome! If you would like to contribute, please follow these steps:
1.  Fork the repository.
2.  Create a new branch (`git checkout -b feature/your-feature-name`).
3.  Make your changes.
4.  Commit your changes (`git commit -m 'Add some feature'`).
5.  Push to the branch (`git push origin feature/your-feature-name`).
6.  Open a Pull Request.
