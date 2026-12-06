<div align="center">

# BondForge

### Quantitative Finance · High-Precision Bond Pricing & Analytics

A fixed-income valuation and analytics platform for cash-flow-based bond pricing, Treasury zero-curve valuation, yield solving, interest-rate risk measurement, and persistent bond records.

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.10-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-20-DD0031?logo=angular)](https://angular.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-supported-4169E1?logo=postgresql)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-Not%20specified-lightgrey)](#)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Product Walkthrough](#product-walkthrough)
- [Core Capabilities](#core-capabilities)
- [System Architecture](#system-architecture)
- [Technology Stack](#technology-stack)
- [Financial Methodology](#financial-methodology)
- [Market Data](#market-data)
- [REST API](#rest-api)
- [Project Structure](#project-structure)
- [Local Setup](#local-setup)
- [Configuration](#configuration)
- [Testing and Verification](#testing-and-verification)
- [Performance Measurement](#performance-measurement)
- [Engineering Decisions and Limitations](#engineering-decisions-and-limitations)
- [Future Improvements](#future-improvements)
- [Acknowledgements](#acknowledgements)

## Overview

**BondForge** is a full-stack fixed-income analytics application built around a deterministic bond-pricing engine.

The project addresses common bond valuation and risk-analysis tasks: generating contractual cash flows, discounting those cash flows using either a flat annual yield or a market zero-rate curve, separating clean price from accrued interest, solving for the yield implied by an observed market price, and measuring interest-rate sensitivity.

The application combines:

- An **Angular dashboard** for entering bond terms and viewing calculation results.
- A **Java 17 / Spring Boot REST API** that performs the financial calculations.
- A calculation layer built around decimal arithmetic and explicit pricing conventions.
- **H2** for the default local configuration and **PostgreSQL** for the persistent database profile.
- Federal Reserve nominal Treasury zero-coupon curve data for curve-based valuation.

The product name **BondForge** is an independent project identity. It does not imply affiliation, endorsement, or authorization by any financial institution.

## Product Walkthrough

The screenshots below show the implemented dashboard and representative successful calculations.

### 1. Overview — market and engine status

The overview brings the platform status, latest loaded Treasury curve observation, available curve tenors, and quick links to the main analytics workflows into one screen.

![BondForge overview dashboard](docs/images/01-overview.webp)

### 2. Bond pricing — instrument inputs

The pricing workspace accepts issue, maturity, and valuation dates; face value; coupon rate; coupon frequency; and day-count convention. The user can select flat-yield pricing or Treasury zero-rate curve pricing.

![BondForge bond pricing inputs](docs/images/02-bond-pricing-inputs.webp)

### 3. Treasury curve pricing — calculation result

The result panel presents clean price, dirty price, accrued interest, scheduled payment count, and the calculation method. This screenshot shows a successful Treasury zero-rate curve calculation.

![BondForge Treasury curve pricing result](docs/images/03-treasury-curve-pricing-result.webp)

### 4. Risk analytics

The risk workspace calculates Macaulay duration, modified duration, and convexity from the bond's discounted cash flows.

![BondForge risk analytics](docs/images/04-risk-analytics.webp)

### 5. Yield-to-maturity solver

The YTM workspace solves for the annual yield implied by a supplied market dirty price. The example shown returns **5.000%**.

![BondForge yield to maturity solver](docs/images/05-yield-to-maturity.webp)

### 6. Saved bonds

The repository workflow stores a bond instrument and retrieves it by its identifier. The screenshot shows the saved record `BF-BOND-001`.

![BondForge saved bonds](docs/images/06-saved-bonds.webp)

## Core Capabilities

| Capability | What it does |
|---|---|
| Flat-yield bond pricing | Discounts scheduled cash flows using a nominal annual yield compounded at the coupon frequency. |
| Treasury curve pricing | Discounts cash flows using continuously compounded zero rates from the loaded curve. |
| Cash-flow schedule generation | Generates coupon and principal cash flows for supported coupon frequencies. |
| Accrued interest | Calculates accrued coupon interest and derives clean price from dirty price. |
| Day-count conventions | Supports `ACT_ACT`, `ACT_360`, `ACT_365_FIXED`, and `THIRTY_360_US`. |
| Yield-to-maturity | Uses numerical root finding to infer yield from a market dirty price. |
| Risk analytics | Calculates Macaulay duration, modified duration, and convexity. |
| Demand forecasting | Provides a constant-elasticity demand forecast endpoint. |
| Market-data integration | Loads the Federal Reserve nominal Treasury zero-rate curve. |
| Bond persistence | Creates and retrieves bond records through Spring Data JPA. |
| Request validation | Validates API inputs and returns structured error responses. |
| Health monitoring | Exposes a Spring Boot Actuator health endpoint. |

## System Architecture

BondForge separates the user interface, API orchestration, financial calculations, market-data handling, and persistence.

```text
┌──────────────────────────────────────────────────────────┐
│                    Angular 20 Dashboard                  │
│                                                          │
│  Overview | Pricing | Risk | YTM | Saved Bonds           │
└────────────────────────────┬─────────────────────────────┘
                             │ HTTP / JSON
                             ▼
┌──────────────────────────────────────────────────────────┐
│                Spring Boot REST API                      │
│                                                          │
│  Controllers · Request Validation · Response DTOs        │
└───────────────┬──────────────────────────┬───────────────┘
                │                          │
                ▼                          ▼
┌──────────────────────────────┐  ┌────────────────────────┐
│     Financial Services       │  │    Persistence Layer  │
│                              │  │                        │
│  Cash-flow schedule          │  │  Spring Data JPA       │
│  Day-count calculations      │  │  H2 / PostgreSQL       │
│  Flat-yield pricing          │  │  Bond records          │
│  Zero-curve pricing          │  └────────────────────────┘
│  Accrued interest            │
│  YTM root solver             │
│  Duration and convexity      │
│  Demand forecast             │
└───────────────┬──────────────┘
                │
                ▼
┌──────────────────────────────┐
│       Market Data Layer      │
│                              │
│  Federal Reserve CSV         │
│  Curve parsing and filtering │
│  Zero-rate curve             │
│  Linear interpolation        │
└──────────────────────────────┘
```

### Calculation flow

1. The dashboard submits bond terms and valuation inputs to the relevant API endpoint.
2. The API validates the request and passes it to the corresponding service.
3. The engine generates the scheduled coupon and principal cash flows.
4. The pricing or analytics service applies the requested yield convention or market curve.
5. The API returns the calculated result as JSON.
6. For persistence operations, Spring Data JPA stores or retrieves the instrument record.

## Technology Stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | Angular 20, TypeScript, SCSS | Dashboard, input forms, navigation, and result presentation |
| Backend | Java 17, Spring Boot 4.0.10 | REST API and application services |
| API | Spring MVC | HTTP endpoints and JSON request/response handling |
| Financial calculations | Java `BigDecimal` and decimal math utilities | Deterministic financial arithmetic |
| Persistence | Spring Data JPA / Hibernate | Bond record storage and retrieval |
| Local database | H2 | Default local execution and testing |
| Persistent database profile | PostgreSQL | Relational persistence |
| Validation | Jakarta Bean Validation | Request validation |
| Build | Maven Wrapper | Reproducible backend build |
| Frontend build | Angular CLI / npm | Frontend development and production build |
| Testing | JUnit 5, Spring Boot Test, MockMvc | Unit and API integration tests |
| Monitoring | Spring Boot Actuator | Application health endpoint |

## Financial Methodology

This section describes the conventions implemented by the engine. Results depend on the supplied bond terms, valuation date, day-count convention, and market inputs.

### 1. Cash-flow generation

The engine generates coupon payments according to the selected frequency:

- `ANNUAL`
- `SEMIANNUAL`
- `QUARTERLY`
- `MONTHLY`

Principal is included in the final maturity cash flow. Coupon amounts are calculated using the face value, coupon rate, and payment frequency. The schedule is generated backwards from maturity; custom first-coupon dates and configurable long stubs are outside the current scope.

### 2. Flat-yield bond pricing

For a nominal annual yield compounded \(m\) times per year, the dirty price is calculated as the present value of future cash flows:

\[
P_{\text{dirty}} =
\sum_{i=1}^{n}
\frac{CF_i}{(1+y/m)^{m t_i}}
\]

Where:

- \(CF_i\) is the \(i\)-th future coupon or principal cash flow.
- \(y\) is the nominal annual yield, represented as a decimal.
- \(m\) is the number of coupon periods per year.
- \(t_i\) is the time to the cash flow in years under the selected time convention.

The flat-yield input is a nominal annual yield compounded at the coupon frequency.

### 3. Clean price, dirty price, and accrued interest

The engine distinguishes between:

- **Dirty price:** the full present value of the remaining contractual cash flows.
- **Accrued interest:** the coupon interest accrued over the current coupon period under the selected convention.
- **Clean price:** the quoted price excluding accrued interest.

\[
P_{\text{clean}} = P_{\text{dirty}} - AI
\]

where \(AI\) is accrued interest.

### 4. Treasury zero-rate curve pricing

For a continuously compounded zero rate \(r(t)\), the discount factor is:

\[
DF(t) = e^{-r(t)t}
\]

The bond dirty price is:

\[
P_{\text{dirty}} =
\sum_{i=1}^{n} CF_i \cdot DF(t_i)
\]

The engine obtains zero rates from the loaded curve and uses linear interpolation between available maturity nodes. It does not extrapolate beyond the final available curve maturity. A short-end extension is supported below the first node only under the implemented short-end eligibility condition.

### 5. Yield-to-maturity solver

The YTM solver searches for the annual yield that makes the flat-yield present value of the scheduled cash flows equal to the supplied market dirty price.

The implementation uses a bisection-based numerical root-finding method with an expandable upper bracket. The returned yield is a decimal value; the dashboard formats it as a percentage.

### 6. Risk analytics

The engine reports three standard fixed-income risk measures:

- **Macaulay duration:** present-value-weighted average time to receive the bond's cash flows.
- **Modified duration:** an approximation of the bond price's percentage sensitivity to a change in yield, based on the engine's nominal-yield convention.
- **Convexity:** a second-order measure of the price-yield relationship.

The metrics are calculated from the discounted cash-flow schedule.

### 7. Demand forecasting

The demand forecast endpoint uses a constant-elasticity model to estimate demand changes in response to a price change. It is a separate analytical capability from the bond valuation calculations.

## Market Data

BondForge loads the Federal Reserve nominal Treasury zero-coupon yield curve dataset.

**Source:** Federal Reserve Board  
**Dataset:** [Nominal Treasury zero-coupon curve data (CSV)](https://www.federalreserve.gov/data/yield-curve-tables/feds200628.csv)

The application uses the dataset's continuously compounded zero-coupon yields for curve-based valuation.

Implementation behavior:

- Converts yield percentages to decimal rates.
- Skips incomplete observations.
- Does not silently replace missing values with zero.
- Selects the latest complete observation available in the bundled dataset.
- Exposes the loaded curve through the market-data API.

**Data freshness:** The repository contains a bundled dataset snapshot. It is not a guaranteed live market feed; Federal Reserve research data may be revised or updated. The dashboard displays the observation date associated with the loaded data.

## REST API

**Local base URL:** `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/bonds/status` | Bond service status |
| `POST` | `/api/v1/bonds/price` | Conventional flat-yield bond pricing |
| `POST` | `/api/v1/bonds/price/curve` | Treasury zero-rate curve pricing |
| `POST` | `/api/v1/bonds/risk` | Duration and convexity analytics |
| `POST` | `/api/v1/bonds/yield-to-maturity` | Solve implied yield from market dirty price |
| `POST` | `/api/v1/bonds` | Create and persist a bond instrument |
| `GET` | `/api/v1/bonds/{bondId}` | Retrieve a stored bond by ID |
| `POST` | `/api/v1/demand/forecast` | Constant-elasticity demand forecast |
| `GET` | `/api/v1/market-data/curve/latest` | Retrieve the latest loaded zero-rate curve |
| `GET` | `/actuator/health` | Application health status |

### Example: flat-yield pricing request

`POST /api/v1/bonds/price`

```json
{
  "issueDate": "2024-01-01",
  "maturityDate": "2031-01-01",
  "valuationDate": "2026-01-01",
  "faceValue": 1000.00,
  "couponRate": 0.06,
  "annualYield": 0.05,
  "frequency": "SEMIANNUAL",
  "convention": "ACT_365_FIXED"
}
```

### Example: Treasury curve pricing request

`POST /api/v1/bonds/price/curve`

```json
{
  "issueDate": "2024-01-01",
  "maturityDate": "2031-01-01",
  "valuationDate": "2026-01-01",
  "faceValue": 1000.00,
  "couponRate": 0.06,
  "frequency": "SEMIANNUAL",
  "convention": "ACT_365_FIXED"
}
```

The curve-pricing request does not include `annualYield`; discounting is performed using the loaded zero-rate curve.

### Example: pricing response

```json
{
  "dirtyPrice": 1043.78437902,
  "accruedInterest": 0.00,
  "cleanPrice": 1043.78437902,
  "numberOfPayments": 14
}
```

The example is a representative flat-yield result for the request shown above. Actual values depend on the request parameters and, for curve pricing, the loaded market curve.

### Request conventions

Coupon rates and yields in the pricing API are decimal values. For example, `0.06` represents 6%. The dashboard accepts percentage-style inputs and converts them for API requests.

Supported enum values:

| Field | Values |
|---|---|
| `frequency` | `ANNUAL`, `SEMIANNUAL`, `QUARTERLY`, `MONTHLY` |
| `convention` | `ACT_ACT`, `ACT_360`, `ACT_365_FIXED`, `THIRTY_360_US` |

## Project Structure

```text
bond-pricing-engine/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ...                    # Spring Boot application,
│   │   │                              # controllers, services, models
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-postgres.properties
│   │       └── ...                    # Market data and configuration
│   │
│   └── test/
│       └── java/                      # Unit and integration tests
│
├── frontend/
│   ├── src/
│   │   ├── app/                       # Angular views and API service
│   │   ├── index.html
│   │   └── styles.scss
│   ├── proxy.conf.json
│   ├── angular.json
│   └── package.json
│
├── docs/
│   └── images/                        # README dashboard screenshots
│
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── SUBMISSION.md
```

## Local Setup

### Prerequisites

- Java 17
- Node.js and npm compatible with the Angular project
- Git
- PostgreSQL only if using the PostgreSQL profile

The Maven Wrapper is included, so a separate Maven installation is not required.

### 1. Clone the repository

```bash
git clone https://github.com/Santa-cyber-coder/bond-pricing-engine.git
cd bond-pricing-engine
```

### 2. Start the backend with the default H2 profile

**Windows PowerShell:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The backend starts on:

```text
http://localhost:8080
```

The default configuration uses an in-memory H2 database. PostgreSQL is not required for this local run.

### 3. Start the Angular frontend

Open a second terminal:

```bash
cd frontend
npm install
npm start -- --proxy-config proxy.conf.json
```

The development frontend is available at:

```text
http://localhost:4200
```

The development proxy forwards API and Actuator requests to the backend on port `8080`.

### 4. Verify the backend

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health"
```

Or open `http://localhost:8080/actuator/health` in a browser.

## Configuration

### Default H2 database

The default application configuration uses an in-memory H2 database for local execution and testing.

### PostgreSQL profile

Create a PostgreSQL database, for example `bondpricing`, and provide credentials through environment variables.

**Windows PowerShell:**

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/bondpricing"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_database_password"

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=postgres"
```

**Linux/macOS:**

```bash
export DB_URL="jdbc:postgresql://localhost:5432/bondpricing"
export DB_USERNAME="postgres"
export DB_PASSWORD="your_database_password"

./mvnw spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=postgres"
```

Do not commit database credentials or other secrets to source control.

## Testing and Verification

Run the backend test suite from the repository root.

**Windows:**

```powershell
.\mvnw.cmd test
```

**Linux/macOS:**

```bash
./mvnw test
```

The latest recorded local test run completed with:

**203 tests passed · 0 failures · 0 errors**

The test suite covers areas including:

- Cash-flow schedule generation.
- Day-count calculations.
- Bond pricing and pricing invariants.
- Yield-to-maturity solving.
- Duration and convexity.
- Zero-rate curve parsing and interpolation.
- Market-data loading.
- Persistence.
- REST API integration.

### Frontend production build

From the `frontend/` directory:

```bash
npm install
npm run build
```

The verified production build generated the Angular application in:

```text
frontend/dist/frontend
```

### End-to-end feature checks

The dashboard workflows were manually exercised against the running backend:

| Workflow | Verification |
|---|---|
| Overview and market curve | Dashboard loaded and displayed API/curve information |
| Flat-yield pricing | Returned clean price, dirty price, accrued interest, and payment count |
| Treasury curve pricing | Returned a curve-based valuation |
| Risk analytics | Returned Macaulay duration, modified duration, and convexity |
| YTM solver | Returned 5.000% for the supplied matching market-price example |
| Saved bonds | Saved and retrieved `BF-BOND-001` with matching instrument fields |

Representative verified outputs for the test bond (face value 1,000, 6% coupon, semiannual payments, 1 January 2024 issue date, 1 January 2031 maturity date, and 1 January 2026 valuation date):

| Measurement | Observed result |
|---|---:|
| Flat-yield clean price at 5% | 1,043.78 |
| Flat-yield dirty price at 5% | 1,043.78 |
| Treasury curve clean price | 1,054.13 |
| Macaulay duration | 4.4105 years |
| Modified duration | 4.3030 |
| Convexity | 22.1003 |
| YTM solved from dirty price 1,043.78 | 5.000% |

The flat-yield and curve-based prices use different discounting inputs, so they are not expected to be identical.

## Performance Measurement

A local in-process pricing benchmark was recorded using:

| Metric | Recorded value |
|---|---:|
| Warm-up iterations | 5,000 |
| Measured iterations | 20,000 |
| Recorded run 1 | 482.047880 µs |
| Recorded run 2 | 476.377955 µs |
| Recorded run 3 | 468.728895 µs |
| Mean measured time | 475.72 µs |
| Approximate throughput | 2,102.36 calculations/second |
| Cash flows in benchmark case | 20 semiannual cash flows |

**Interpretation:** These are local in-process measurements of the calculation path. They do not represent HTTP request latency or end-to-end throughput and exclude database, network, and deployment overhead. They should be treated as an indicative local benchmark, not a production capacity claim.

## Engineering Decisions and Limitations

The implementation emphasizes deterministic calculation behavior, explicit conventions, immutable zero-rate curve structures, decimal arithmetic, input validation, and automated tests.

Current scope limitations:

- No business-day calendar adjustments.
- No ex-coupon pricing.
- No configurable long stubs or custom first-coupon dates.
- Linear interpolation is used between zero-rate curve nodes.
- Extrapolation beyond the final curve node is rejected.
- Short-end handling is limited to the implemented eligibility condition.
- The bundled Federal Reserve dataset is a snapshot, not a guaranteed live market feed.
- The local benchmark excludes HTTP, database, and network overhead.

These boundaries are stated explicitly so users can understand which pricing behaviors are currently supported.

## Future Improvements

Potential next steps include:

- Deploying the frontend, API, and PostgreSQL database to managed hosting.
- Adding business-day calendars and configurable payment-date adjustments.
- Supporting custom coupon schedules and additional stub conventions.
- Adding curve freshness indicators and a controlled market-data refresh workflow.
- Expanding automated API contract and browser-based end-to-end testing.
- Adding structured observability, metrics, and deployment health checks.

## Acknowledgements

- Federal Reserve Board for the publicly available nominal Treasury zero-coupon curve data.
- Open-source maintainers of Java, Spring Boot, Angular, PostgreSQL, and the supporting libraries.

---

<div align="center">

**BondForge** · Quantitative Finance

Built as a fixed-income engineering project for the Yubi Engineering Campus Challenge.

[GitHub Repository](https://github.com/Santa-cyber-coder/bond-pricing-engine)

</div>
