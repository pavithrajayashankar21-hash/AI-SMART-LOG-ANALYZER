# AI-Powered Smart Log Analyzer & Auto-Debugger

An automated backend log monitoring and root-cause analysis system built using **Core Java (Java 11+ HttpClient)**, **Google Gemini AI API**, **MySQL (JDBC)**, and **Docker**.

## Key Features
- **Automated Log Parsing:** Continuously scans server error logs (`application.log`) to detect critical exceptions and anomalies.
- **Generative AI Root-Cause Analysis:** Integrates with Google Gemini API via Java's native `HttpClient` to generate plain-English root causes and actionable fixes for each error.
- **Persistent Storage:** Stores parsed log metadata alongside AI-generated solutions in a **MySQL** database using JDBC `PreparedStatement`.
- **Containerized Deployment:** Packaged with **Docker** for consistent execution across Linux environments.

## Tech Stack
- **Language:** Core Java (OOPs, File I/O, Collections, Java 11+ `HttpClient`)
- **AI Integration:** Google Gemini REST API
- **Database:** MySQL, JDBC
- **DevOps & OS:** Docker, Linux

## How to Run
1. Update `YOUR_GEMINI_API_KEY_HERE` in `GeminiService.java` and database credentials in the JDBC configuration.
2. Create the MySQL table and add the AI solution column:
   ```sql
   ALTER TABLE log_anomalies ADD COLUMN ai_solution TEXT;
   ```
   Build and run using Docker or compile directly via javac.
