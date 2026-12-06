# High-Precision Bond Pricing Engine

A deterministic bond pricing and analytics engine built with Java 17 and Spring Boot. The system supports conventional bond valuation, zero-coupon yield curve pricing, yield-to-maturity solving, risk analytics, demand forecasting, and bond persistence.

## Key Features

- **Bond valuation:** Calculate dirty price, accrued interest, and clean price using a nominal annual yield.
- **Market curve pricing:** Price bonds using continuously compounded zero-coupon Treasury yields.
- **Cash-flow generation:** Generate coupon and principal payment schedules for multiple coupon frequencies.
- **Day-count conventions:** ACT/ACT ISDA, ACT/360, ACT/365 Fixed, and 30/360 US.
- **Yield-to-maturity:** Solve for the yield implied by a market dirty price using a numerical bisection method.
- **Risk analytics:** Calculate Macaulay duration, modified duration, and convexity.
- **Demand forecasting:** Estimate demand using a constant-elasticity model.
- **Market data integration:** Load and expose the Federal Reserve nominal Treasury yield curve.
- **Persistence:** Store and retrieve bond records using Spring Data JPA.
- **Input validation:** Validate API requests and return structured error responses.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.0.10 |
| Build | Maven Wrapper |
| REST API | Spring MVC |
| Persistence | Spring Data JPA |
| Default database | H2 |
| Production database option | PostgreSQL |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring Boot Test, MockMvc |

## Architecture

The application follows a layered architecture:

```text
REST API Layer
      |
      v
Service Layer
      |
      v
Financial Calculation Engine
      |
      +---- Cash Flow Schedule Generator
      |
      +---- Day Count Calculator
      |
      +---- Bond Price Calculator
      |
      +---- Accrued Interest Calculator
      |
      +---- Yield-to-Maturity Solver
      |
      +---- Risk Calculator
      |
      +---- Demand Forecast Model

Persistence Layer
      |
      v
H2 / PostgreSQL

Market Data Layer
      |
      v
Federal Reserve Yield Curve CSV
      |
      v
Zero Rate Curve and Interpolation
```

## Requirements

- Java 17
- Maven 3.10.2 or 3.10.x
- Git (optional, for cloning the repository)

The Maven Wrapper is included, so a separate Maven installation is not required.

## Run the Application

Clone the repository:

```bash
git clone https://github.com/Santa-cyber-coder/bond-pricing-engine.git
cd bond-pricing-engine
```

Run the application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Run on Linux/macOS:

```bash
./mvnw spring-boot:run
```

The default configuration uses an in-memory H2 database. PostgreSQL is not required for the default local run.

The API is available at:

```text
http://localhost:8080
```

## Run Tests

Windows:

```powershell
.\mvnw.cmd test
```

Linux/macOS:

```bash
./mvnw test
```

The automated test suite covers cash-flow generation, day-count calculations, pricing invariants, yield solving, risk calculations, curve interpolation, market-data loading, persistence, and REST API integration.

## REST API Reference

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/bonds/status` | Bond service status |
| POST | `/api/v1/bonds/price` | Conventional bond pricing |
| POST | `/api/v1/bonds/price/curve` | Zero-rate curve pricing |
| POST | `/api/v1/bonds/risk` | Bond risk analytics |
| POST | `/api/v1/bonds/yield-to-maturity` | Calculate implied YTM |
| POST | `/api/v1/bonds` | Create and persist a bond |
| GET | `/api/v1/bonds/{bondId}` | Retrieve a stored bond |
| POST | `/api/v1/demand/forecast` | Demand forecasting |
| GET | `/api/v1/market-data/curve/latest` | Retrieve the latest loaded yield curve |

### Example: Conventional Bond Pricing

`POST /api/v1/bonds/price`

```json
{
  "issueDate": "2025-01-01",
  "maturityDate": "2027-01-01",
  "valuationDate": "2026-04-01",
  "faceValue": 1000.00,
  "couponRate": 0.08,
  "annualYield": 0.07,
  "frequency": "SEMIANNUAL",
  "convention": "ACT_365_FIXED"
}
```

### Example: Zero-Rate Curve Pricing

`POST /api/v1/bonds/price/curve`

```json
{
  "issueDate": "2024-11-27",
  "maturityDate": "2031-11-27",
  "valuationDate": "2026-11-27",
  "faceValue": 1000.00,
  "couponRate": 0.05,
  "frequency": "ANNUAL",
  "convention": "ACT_ACT"
}
```

### Example Response

```json
{
  "dirtyPrice": 1007.30005726,
  "accruedInterest": 0.00,
  "cleanPrice": 1007.30005726,
  "numberOfPayments": 7
}
```

The response values depend on the loaded market curve and request parameters.

## Financial Methodology

### Conventional Bond Pricing

The dirty price is calculated as the present value of future cash flows:

\[
P_{\text{dirty}} =
\sum_{i=1}^{n}
\frac{CF_i}{(1+y/m)^{m t_i}}
\]

Where:

- \(CF_i\) is the future cash flow.
- \(y\) is the nominal annual yield.
- \(m\) is the coupon frequency.
- \(t_i\) is the time to payment in years.

Clean price is calculated as:

\[
P_{\text{clean}} =
P_{\text{dirty}} - AI
\]

Where \(AI\) represents accrued interest.

### Zero-Coupon Yield Curve Pricing

The engine uses continuously compounded zero rates:

\[
DF(t) = e^{-r(t)t}
\]

\[
P_{\text{dirty}} =
\sum_{i=1}^{n} CF_i \times DF(t_i)
\]

The zero-rate curve uses linear interpolation between available maturity nodes. Extrapolation beyond the available curve is not supported.

### Yield-to-Maturity

The implied yield is solved numerically using a bisection-based root-finding algorithm, with an expandable upper bracket.

### Risk Analytics

The engine calculates:

- Macaulay duration
- Modified duration
- Convexity

These metrics are derived from the discounted cash-flow schedule.

## Market Data

The application includes a Federal Reserve nominal Treasury yield curve dataset.

**Source:** Federal Reserve Board

https://www.federalreserve.gov/data/yield-curve-tables/feds200628.csv

The dataset provides continuously compounded zero-coupon Treasury yields for maturities from 1 to 30 years.

Implementation details:

- Yields are converted from percentages into decimal rates.
- Incomplete observations are skipped.
- Missing values are not silently replaced with zero.
- The loader selects the latest complete observation available in the bundled dataset.

The bundled dataset is a snapshot and is not a live market feed. Federal Reserve research data may be revised or updated.

## Database Configuration

### Default: H2

The default application configuration uses an in-memory H2 database for straightforward local execution and testing.

### Optional: PostgreSQL

Set the following environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/bondpricing
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
```

Activate the PostgreSQL profile:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

Do not commit database credentials to source control.

## Monitoring

Spring Boot Actuator health endpoint:

```text
GET /actuator/health
```

## Engineering Considerations and Scope

The implementation emphasizes deterministic calculations, immutable market curve structures, decimal arithmetic, request validation, and automated invariant testing.

Current scope limitations include:

- No business-day calendar adjustments.
- No ex-coupon pricing.
- No configurable long-stub or custom first-coupon-date support.
- Linear interpolation is used for zero rates.
- Curve extrapolation is deliberately rejected.
- The bundled market dataset is a historical snapshot rather than a live feed.

These assumptions are documented to make the supported pricing behavior explicit.

## Project Status

The backend currently includes pricing, curve integration, risk analytics, demand forecasting, persistence, and REST API integration.

Automated verification: **203 tests passing, 0 failures, 0 errors** in the latest local test run.

---

**Project:** High-Precision Bond Pricing Engine
**Organization:** Yubi Engineering Campus Challenge
**Repository:** https://github.com/Santa-cyber-coder/bond-pricing-engine