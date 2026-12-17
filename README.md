# Banking API Automation (REST Assured + Java, Cucumber BDD)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for a core banking REST API:
accounts, deposits, withdrawals, transfers and transaction history, including the validation,
insufficient-funds, not-found and unauthorised paths.

There is no public demo bank API, so the API contract is implemented as a **WireMock stub** that
ships inside the repository (`src/test/resources/wiremock/mappings`). The stub starts on a random
port at the beginning of the test run and the suite runs against it, which makes the build
self-contained and deterministic on CI. Point `base.url` at a real deployment to run the same
scenarios against it. The stub uses WireMock scenario states for stateful flows (a deposit changes
the balance returned afterwards) and response templating to echo request values and compute totals.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call a service
class (the API equivalent of a page object) and share a per-scenario `ScenarioContext` through
PicoContainer. Every scenario's HTTP transcript is attached to the Cucumber report.

Matching UI frameworks for the banking domain: `banking-selenium-java` and `banking-playwright-dotnet`.

## Features and scenarios (20)

| Feature (tag) | Scenario |
|---|---|
| accounts (`@accounts`) | An account can be fetched by id |
| accounts | An unknown account returns 404 with an error code |
| accounts | A customer's accounts are listed |
| accounts | Calls without an API key are rejected |
| money-movements (`@payments`) | A deposit is booked and increases the balance |
| money-movements | A deposit of zero is rejected |
| money-movements | A withdrawal within the balance is booked as a debit |
| money-movements | A withdrawal above the balance is refused |
| money-movements | A transfer between two accounts completes with a reference |
| money-movements | A transfer to an unknown account fails |
| money-movements | A transfer without a destination account is rejected |
| transactions (`@transactions`) | The full statement lists every transaction |
| transactions | The statement can be filtered to debits |
| standing-orders (`@standing-orders`) | A monthly standing order is set up as active |
| standing-orders | A standing order with a zero amount is rejected |
| standing-orders | A standing order starting in the past is refused |
| standing-orders | An account's standing orders are listed |
| standing-orders | Cancelling a standing order marks it cancelled |
| standing-orders | Cancelling the same standing order twice is a conflict |
| standing-orders | An unknown standing order returns 404 |

Responses are also validated against JSON schemas in `src/test/resources/schemas`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@payments"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `embedded` (start the WireMock stub); any `https://...` targets a deployment |
| API key | `-Dapi.key` / `API_KEY` | `portfolio-demo-key` (what the stub expects in `X-Api-Key`) |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |

Reports: `target/cucumber-reports/cucumber.html` (with the HTTP transcript per scenario) and
`cucumber.json`; TestNG output under `target/surefire-reports`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/bank/api/
  config/ConfigReader.java        config.properties + system property / env overrides
  client/ApiClient.java           base request specification (base URL, JSON, API key, log filter)
  client/TrafficLogFilter.java    records requests and responses for the report
  services/BankingService.java    accounts, deposits, withdrawals, transfers, transactions
src/test/java/com/bank/api/bdd/
  hooks/Hooks.java                WireMock lifecycle, state reset, transcript attachment
  steps/                          CommonSteps, BankingSteps
  support/ScenarioContext.java    per-scenario state (service, last response, remembered values)
  runners/TestRunner.java         Cucumber + TestNG runner
src/test/resources/
  features/                       accounts, money-movements, transactions, standing-orders
  schemas/                        account, transaction, error
  wiremock/mappings/              the API stub (accounts, money-movements, transactions, unauthorized)
  config.properties
```
