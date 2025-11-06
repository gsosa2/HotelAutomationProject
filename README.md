# Hotel Data Automation (Java + Selenium + SQLite)

## Quickstart

```bash
# 1) Ensure Java 17 and Maven are installed
java -version
mvn -v

# 2) (Optional) Install GeckoDriver manually, or let WebDriverManager handle it
# macOS (Homebrew): brew install geckodriver
# Windows: download from https://github.com/mozilla/geckodriver/releases and add to PATH

# 3) Build & test
mvn -q -DskipTests=false test

# 4) Run (scraper)
mvn -q -DskipTests=true exec:java -Dexec.mainClass="com.example.hotels.Main"
```

> The scraper uses **Firefox (GeckoDriver)**. By default, WebDriverManager will download and configure the driver automatically on first run. If you prefer manual setup, remove WebDriverManager usage in `PricelineScraper` and ensure `geckodriver` is on your PATH.

## What it does
- Scrapes hotel prices for chosen hotels/cities across the date range (Nov 15 → May 1).
- Stores results in **SQLite** (`data/hotels.sqlite`).
- Queries the **10 lowest prices per hotel×city**.
- Exports tables to **Word (.docx)** files in `out/`.

## Notes
- Real travel sites change DOMs and rate-limit bots. The scraper here is a **starting point**; selectors may need tweaking.
- Tests are **AAA (Arrange-Act-Assert)** and avoid live web calls.
