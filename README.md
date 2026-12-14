# BudgetApp26
BudgetApp26 is a Java/Spring Batch application that imports bank and card statements, categorizes transactions using merchant-name rules, stores the transactions in an in-memory HSQLDB database, and produces simple local reports.
The app has no web interface. It processes statements automatically when it starts, prints the normalized transactions to CSV, and generates PNG charts.
## What it produces
- `reports/all-transactions.csv` — all imported transactions, ordered by date
- `reports/incomeAndExpenditure.png` — overall income versus expenditure
- `reports/expensesPieChart.png` — expenditure grouped by transaction category
The reports are created in the directory from which the application is run, so the `reports/` directory must already exist.
## Supported statement sources
Place exported statements in `statements/` using the exact filenames below:
| Source | Filename |
| --- | --- |
| Amazon | `amazon-txns.csv` |
| Amex (older format) | `amex-txns.csv` |
| Amex (2026 format) | `amex-txns-2026-format.csv` |
| Barclays | `barclays-txns.csv` |
| Cahoot | `cahoot-txns.txt` |
| Co-op | `coop-txns.csv` |
| First Direct | `first-direct-txns.csv` |
| HSBC | `hsbc-txns.csv` |
| Nationwide | `nationwide-txns.csv` |
| NatWest | `natwest-txns.csv` |
| Revolut | `revolut-txns.csv` |
| Tesco | `tesco-txns.csv` |
| TSB | `tsb-txns.csv` |
| Zopa Biscuit | `zopa-biscuit-txns.csv` |
Missing statement files are allowed and skipped. Use the export format already accepted by the corresponding parser; do not rename columns or remove headers unless you update the parser. First Direct has a parser in the source tree, but it is not currently included in the startup job chain.
## Requirements
- JDK 26
- Internet access on the first Gradle dependency download
- A shell with the repository root as its working directory
The Gradle wrapper downloads and runs Gradle 9.5.1, so a separate Gradle installation is not required.
## Quick start
1. Clone the repository and enter it.
   ```bash
   git clone <repository-url>
   cd BudgetApp26
   ```
2. Create the input and output directories.
   ```bash
   mkdir -p statements reports
   ```
3. Add the statement exports you want to process under `statements/`, using the filenames in the table above.
4. Start the application:
   ```bash
   ./gradlew bootRun
   ```
   On Windows:
   ```bat
   gradlew.bat bootRun
   ```
5. Review `reports/` after the batch job completes.
## How processing works
For each configured statement source, Spring Batch:
1. Reads rows from `statements/<source filename>`.
2. Parses dates, descriptions, amounts, and account details.
3. Applies built-in merchant/category rules.
4. Writes normalized transactions to the in-memory database.
5. Exports one combined CSV and creates two charts.
Positive values represent income and negative values represent expenditure. The chart and pie-chart steps use that sign convention.
## Transaction categories
Built-in categorization rules live in:
- `src/main/java/com/example/budgetapp26/categorization/TxnCategorizationUtil.java`
- `src/main/java/com/example/budgetapp26/categorization/TransactionCategory.java`
Merchant description matching is case-insensitive and controlled by the merchant strings in `TxnCategorizationUtil`. Add or change entries there to teach the app about new merchants. Transactions without a matching rule are assigned `Miscellaneous`.
## Configuration
Application logging and name settings are in `src/main/resources/application.properties`.
Spring Batch jobs are enabled at startup by default. The following property can disable them for tests or for a custom launch:
```properties
spring.batch.job.enabled=false
```
Amazon and Amex payment filtering is controlled in `src/main/resources/transaction.properties`:
```properties
skip.amazon.payments=false
skip.amex.payments=false
```
## Data storage and privacy
The database is an in-memory HSQLDB instance. Import data is available only while the application process is running and is not persisted across launches. Imported statements and generated reports remain local files.
Statements can contain sensitive financial data. Keep them private and do not commit `statements/` or `reports/` to source control. Both directories should be added to `.gitignore` if they are not already ignored by local repository policy.
## Tests
Run the unit test suite:
```bash
./gradlew test
```
Build the application without starting it:
```bash
./gradlew build
```
## Project structure
```text
src/main/java/.../batch/       Spring Batch readers, processors, writers, and chart tasklets
src/main/java/.../categorization/ Transaction categories and merchant rules
src/main/java/.../datasource/  HSQLDB and transaction configuration
src/main/java/.../entities/    JPA account and transaction models
src/main/java/.../repository/  Spring Data repository
src/main/resources/            Application and transaction properties
src/test/java/                 Unit and integration tests
statements/                    Statement exports supplied by the user
reports/                       Generated CSV and PNG reports
```
## License
This project is licensed under the Apache License 2.0. See [LICENSE](LICENSE).