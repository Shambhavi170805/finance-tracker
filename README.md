# FinanceTracker (CLI)

Simple CLI finance tracker that stores transactions in a MySQL database and provides:

- Add transaction (income/expense)
- View all transactions
- Category summary for a month
- Monthly report (total income, total expenses, remaining balance)

## Project layout

- `pom.xml` - Maven manifest
- `schema.sql` - SQL to create `financetracker` DB and `transactions` table
- `src/main/java/com/financetracker` - Java source files
  - `Main.java` - program entry
  - `CLI.java` - interactive menu and input handling
  - `Database.java` - JDBC connection helper (reads `DB_URL`, `DB_USER`, `DB_PASS` env vars)
  - `Transaction.java` - model
  - `TransactionDAO.java` - DB operations (add, list, summaries)

## Database setup

1. Start MySQL and create the database + table:

   - Using the included `schema.sql` file:

     mysql -u root -p < schema.sql

   - Or run the SQL inside a MySQL client.

2. Configure environment variables (optional). Defaults are:

   - `DB_URL` = `jdbc:mysql://localhost:3306/financetracker?useSSL=false&serverTimezone=UTC`
   - `DB_USER` = `root`
   - `DB_PASS` = `` (empty)

   Set them in your shell if needed, for example (zsh):

   ```bash
   export DB_USER=myuser
   export DB_PASS=mypassword
   export DB_URL='jdbc:mysql://localhost:3306/financetracker?useSSL=false&serverTimezone=UTC'
   ```

## Build & Run

From the project root:

```bash
mvn compile exec:java
```

The program will present a simple numbered menu. When adding an expense, the CLI will store the amount as a negative value (if you choose Expense) so that reports can distinguish income vs expenses.

## Notes & assumptions

- Expenses are stored as negative amounts; incomes are stored as positive amounts.
- Date input accepts `YYYY-MM-DD`. If left blank when adding, today's date is used.
- Category summary and monthly report default to current month if you press Enter at the prompt.

## Next steps (optional)

- Add input validation and better error messages.
- Add tests for DAO methods.
- Add migration handling (Flyway/Liquibase) instead of raw SQL.

## Seeding example data

If you want to insert the example rows shown in the prompt, run the `SeedData` utility after ensuring the DB is available and credentials are set:

```bash
# compile then run (example)
mvn compile
# run the SeedData class
mvn exec:java -Dexec.mainClass="com.financetracker.SeedData"
```

If Maven is not installed locally, use the `schema.sql` file to create the database and insert example rows by running it in your MySQL client.

## Quick run without Maven

If you don't want to use Maven on this machine, there's a helper script that compiles the Java sources with `javac` and runs the CLI. It requires the MySQL Connector/J jar to be placed into the `lib/` folder.

1. Download the MySQL Connector/J jar into `lib/` (example):

```bash
mkdir -p lib
curl -L -o lib/mysql-connector-java-8.0.33.jar \
  https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/mysql-connector-java-8.0.33.jar
```

2. Make the script executable and run it:

```bash
chmod +x build-and-run.sh
./build-and-run.sh
```

This will compile sources into `out/` and start `com.financetracker.Main`. If you need to seed example data first, ensure the DB exists and run the `SeedData` utility as described above.
