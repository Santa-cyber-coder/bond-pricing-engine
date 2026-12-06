# Yubi Engineering Campus Challenge – Submission
#

Problem Number & Title: Problem 1 – High-Precision Bond Pricing Engine

Candidate Name: Santhiya S

Institution & Roll Identifier: VELLORE INSTITUTE OF TECHNOLOGY- AP | 23BCE8588

GitHub Repository Link:[[https://github.com/your-username/bond-pricing-engine](https://github.com/your-username/bond-pricing-engine)]

Target Commit Hash:490fa635ee995123b8cc5fe542cf590458195187

---

## 1. Problem Definition


## 1. Problem Definition

The High-Precision Bond Pricing Engine provides deterministic valuation and analytics for fixed-income instruments. It calculates bond prices using contractual cash flows and market yields, supports zero-coupon yield curves, and exposes risk and demand analytics through REST APIs.

## 2. Approach, Use Case and Trade-offs

The engine separates cash-flow generation, financial conventions, pricing, market data, persistence and API layers. This modular design supports independent testing and maintenance.

It supports conventional coupon bonds, multiple coupon frequencies, four day-count conventions, yield-to-maturity solving, duration, convexity and constant-elasticity demand forecasting.

The implementation prioritizes deterministic calculations and transparent financial assumptions over broad instrument coverage.

## 3. Architecture and Quantitative Methodology

**Technology:** Java 17, Spring Boot, Maven, Spring Data JPA, PostgreSQL and H2.

**Pricing methodology:**
- Cash flows are generated backwards from maturity, with principal repaid at maturity.
- Conventional bond valuation discounts scheduled cash flows using the nominal yield and coupon frequency.
- Curve valuation uses continuously compounded zero rates and discount factors.
- Zero-rate interpolation is linear between available maturity nodes.
- Yield-to-maturity is solved numerically using bisection with an expandable upper bracket.
- Risk analytics calculate Macaulay duration, modified duration and convexity.
- Demand forecasting uses a constant-elasticity model.

The Federal Reserve nominal Treasury yield-curve dataset supplies market observations. Incomplete observations are skipped rather than treated as zero rates.

## 4. Invariants, Concurrency and Edge Conditions

The implementation validates pricing inputs, coupon frequencies, dates, curve maturities and rate values. Curve points are immutable and must have strictly increasing maturities. Extrapolation beyond available curve nodes is rejected.

Financial calculations use `BigDecimal` and controlled decimal precision. The numerical YTM solver uses a bounded iterative method. Services are stateless where practical, and market-curve data is exposed through an immutable representation.

The automated suite currently reports **203 tests passing, with zero failures, errors or skips**.

## 5. User Interface and API

The backend exposes REST endpoints for conventional pricing, curve pricing, risk, yield-to-maturity, bond persistence, demand forecasting and market-data retrieval.

The application supports H2 for local execution and PostgreSQL through a dedicated Spring profile. Actuator health checks provide application status.


## 6. Empirical Evaluation

**Test environment:** Windows 11, Java 17.0.10, Maven 3.10.2, Spring Boot 4.0.10.

**Automated validation:** 203 tests passed, with zero failures, errors or skips.

**Pricing microbenchmark:** Three independent runs were performed using a 20-cash-flow semiannual coupon bond. Each run used 5,000 warm-up iterations followed by 20,000 measured pricing calculations.

| Run | Average latency | Throughput |
|---|---:|---:|
| 1 | 482.05 µs | 2,074.48 calculations/sec |
| 2 | 476.38 µs | 2,099.17 calculations/sec |
| 3 | 468.73 µs | 2,133.43 calculations/sec |
| **Mean** | **475.72 µs** | **2,102.36 calculations/sec** |

These are local single-process microbenchmark measurements, not production load-test results. The benchmark uses direct in-process pricing calls and excludes HTTP, database and network overhead. Results may vary with JVM warm-up, hardware and system load.


## 7. Trade-offs and Scalability

The current design uses a single Spring Boot application to avoid distributed-system overhead. Immutable market data and stateless pricing services support concurrent request handling. At higher loads, database connection pooling, caching, batch valuation and profiling-guided optimization are appropriate next steps.

Current limitations include no business-day calendar adjustments, ex-coupon handling, configurable long stubs or custom first coupon dates. Curve interpolation is linear and extrapolation is intentionally unsupported. The bundled market-data file is a dated snapshot, not a live feed.

## 8. AI Assistance Audit Log

AI assistance was used for implementation guidance, test design, debugging, benchmarking and documentation. All generated suggestions were reviewed and validated locally.

AI Development Utilities Used:

ChatGPT (OpenAI – GPT-6): Used as an AI development assistant for implementation guidance, Java and Angular debugging, test-case suggestions, troubleshooting, benchmarking explanations and technical documentation.

One AI-generated benchmark draft referenced the nonexistent day-count enum constant `ACT_ACT_ISDA`. Compilation exposed the error. Inspection of `DayCountConvention.java` confirmed that the supported enum constant is `ACT_ACT`. The benchmark was corrected and successfully recompiled.

Final implementation and test results were verified locally.

Final implementation and test results were reviewed locally.