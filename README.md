# E-commerce REST API Test Automation Framework

## 1. Overview

This repository contains a robust test automation framework for a headless E-commerce REST API. It is designed to validate the functionality, reliability, and integrity of the API endpoints, ensuring that the backend services perform as expected.

The framework is built using Java and leverages industry-standard tools like Maven, TestNG, and REST Assured to create clear, maintainable, and scalable automated tests.

## 2. Features

*   **End-to-End API Testing:** Covers all major functionalities of the e-commerce API.
*   **Schema Validation:** Ensures API responses adhere to the defined contracts.
*   **Data-Driven:** Uses `JavaFaker` to generate realistic test data.
*   **Detailed Reporting:** Integrates with Allure Framework to generate interactive and comprehensive test reports.
*   **CI/CD Ready:** Built with Maven, allowing for easy integration into continuous integration pipelines.

## 3. Tech Stack

| Component           | Technology                               |
| ------------------- | ---------------------------------------- |
| **Language**        | `Java 11`                                |
| **Build Tool**      | `Apache Maven`                           |
| **Testing Framework** | `TestNG`                                 |
| **API Automation**  | `REST Assured`                           |
| **Test Reporting**  | `Allure Framework`                       |
| **Assertions**      | `Hamcrest`                               |
| **Data Generation** | `JavaFaker`                              |
| **JSON Processing** | `Jackson`                                |
| **Utilities**       | `Lombok`                                 |

## 4. Prerequisites

To run this project, you will need the following installed on your machine:

*   **Java Development Kit (JDK) 11** or higher.
*   **Apache Maven**.

## 5. Getting Started

Follow these steps to get the project up and running on your local machine.

**1. Clone the Repository**
```sh
git clone https://github.com/your-username/Ecommerce_REST_API.git
```

**2. Navigate to the Project Directory**
```sh
cd Ecommerce_REST_API
```

**3. Build the Project and Install Dependencies**
```sh
mvn clean install
```
This command will download all the required dependencies defined in the `pom.xml` and build the project.

## 6. How to Run Tests

To execute the entire test suite, run the following Maven command from the root of the project:

```sh
mvn clean test
```
This command will clean the project, compile the source code, and trigger the test run configured in `src/test/java/org/example/runner/testng.xml`.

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
│           │   ├── api         # API client/wrapper classes
│           │   ├── core        #  Routes, spec
│           │   ├── data providers        #  provide data to test
│           │   ├── POJOs      # POJOs for request/response bodies
│           │   ├── runner      # TestNG XML runners
│           │   ├── tests       # TestNG test classes
│           │   └── utils       # Utility classes
├── .gitignore
├── pom.xml           # Maven Project Object Model
├── README.md         # Project documentation
└── allure-results    # Raw Allure report data (generated after test run)
```

## 9. Contributing

Contributions are welcome! If you would like to contribute, please follow these steps:
1.  Fork the repository.
2.  Create a new branch (`git checkout -b feature/your-feature-name`).
3.  Make your changes.
4.  Commit your changes (`git commit -m 'Add some feature'`).
5.  Push to the branch (`git push origin feature/your-feature-name`).
6.  Open a Pull Request.
