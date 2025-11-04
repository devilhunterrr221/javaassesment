# Alaska Legislature Senate Scraper (Java + Selenium)

## Overview
This project scrapes data from [https://akleg.gov/senate.php](https://akleg.gov/senate.php) and extracts the following fields:
- Name
- Title
- Position
- Party
- Address
- Phone
- Email
- URL

## Technologies Used
- **Java 11+**
- **Selenium WebDriver**
- **WebDriverManager**
- **Gson (for JSON serialization)**

## How to Run
1. Install Java 11+ and Maven.
2. Run the following commands:
   ```bash
   mvn clean compile
   mvn exec:java -Dexec.mainClass="AkLegSenateScraper"
   ```
3. The output JSON will be generated at:
   ```bash
   output/senate_members.json
   ```

## Time Taken
Approx. **2.5 hours** (including code design, testing, and documentation).

## Notes
- The scraper uses a regex-based extraction approach for flexibility.
- You can adjust sleep durations or add WebDriver explicit waits if needed.
