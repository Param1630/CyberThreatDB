# CyberThreatDB
### Database-Centric Cyber Threat Intelligence and Security Event Correlation System

CyberThreatDB is a JavaFX desktop application backed by MySQL. It provides a structured way to maintain cyber-threat records, threat indicators (IPs, URLs and file hashes), observed security events, incident investigations, correlation results and incident-status audit history.

> **Project scope:** This is an academic prototype using manually entered and sample security-event records. It does not perform live SIEM log ingestion, automated threat-intelligence feed collection, or production authentication. Correlation is rule-based and intended to support analyst review; a match is an investigative lead, not proof of malicious activity.

## Application preview

| Dashboard | Threats |
|---|---|
| ![Dashboard](screenshots/01-dashboard.webp) | ![Threats](screenshots/02-threats.webp) |

| Indicators | Security Events |
|---|---|
| ![Indicators](screenshots/03-indicators.webp) | ![Security Events](screenshots/04-security-events.png) |

| Incidents | Correlation Reports |
|---|---|
| ![Incidents](screenshots/05-incidents.png) | ![Correlation Reports](screenshots/06-correlation-reports.png) |

| Unmatched Events | Audit Logs |
|---|---|
| ![Unmatched Events](screenshots/07-unmatched-events.png) | ![Audit Logs](screenshots/08-audit-logs.webp) |

## Demo video\n\n[Watch/download the short application walkthrough](demo/CyberThreatDB_Short_Demo.mp4).\n\n## Features

- Dashboard with dynamic counts for threats, security events, incidents and threat indicators.
- Threat management: maintain threat name, type, severity and description.
- Threat-indicator management: store IP, URL and hash indicators with confidence scores.
- Security-event management: record event type, source/destination details, event time, severity, URL, file hash and description.
- Incident management: create incidents, link events to investigations and update incident status.
- Event-to-indicator correlation using SQL stored procedure rules.
- Correlation reports showing matched indicators and related threat/incident information.
- Unmatched-event view for events without a current indicator match.
- Audit log for incident status changes.
- MySQL relational schema with primary keys, foreign keys, constraints, indexes and views.
- JavaFX interface with a dark SOC-style dashboard and searchable data tables.

## Technology stack

- Java (Maven compiler release 21)
- JavaFX 21.0.8
- MySQL 8.0+
- JDBC
- MySQL Connector/J 9.5.0
- IntelliJ IDEA (development environment)

## Repository structure

```text
CyberThreatDB/
├── README.md
├── .gitignore
├── application/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/cyberthreatdb/
│           │   ├── Main.java
│           │   ├── DataTableScreen.java
│           │   ├── DBConnection.java
│           │   └── ThreatController.java
│           └── resources/
│               └── cybertheme.css
├── database/
│   ├── 01_schema_sample_data_and_views.sql
│   └── 02_procedures_and_triggers.sql
└── screenshots/
    └── application screenshots
```

## Database setup

1. Install MySQL Server 8.0 or later and start the MySQL service.
2. Open MySQL Workbench and connect to your local server.
3. Open `database/01_schema_sample_data_and_views.sql` and execute it. This creates the `cyberthreatdb` schema, seven relational tables, sample records and the exported views.
4. Open `database/02_procedures_and_triggers.sql` and execute it. This creates:
   - `sp_correlate_events()`
   - `sp_update_incident_status(p_incident_id, p_new_status)`
   - `trg_incident_status_audit`
5. Confirm that the schema and database objects were created successfully.

The first SQL file is an export from the project's MySQL database. It includes the tables, sample data and four views. The procedures and trigger are supplied separately because they were not present in the exported dump.

## Configure database connection

The application reads connection settings from environment variables. Do not put your database password into source code.

Set these environment variables before launching the application:

**Windows PowerShell (current terminal session):**

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/cyberthreatdb"
$env:DB_USER="root"
$env:DB_PASSWORD="YOUR_LOCAL_MYSQL_PASSWORD"
```

Replace `YOUR_LOCAL_MYSQL_PASSWORD` with your own local MySQL password. Do not commit it to GitHub.

`DB_URL` is explicitly set to the lowercase schema name created by the SQL export. If you use a different schema name, update the URL accordingly.

## Run the application

1. Install JDK 21 or later and Apache Maven.
2. Open a terminal in the repository's `application` directory.
3. Set the database environment variables shown above in that terminal.
4. Run:

```bash
mvn clean javafx:run
```

The Maven configuration downloads JavaFX and MySQL Connector/J dependencies automatically.

## Main database entities

| Table | Purpose |
|---|---|
| `user` | Application user/analyst records |
| `threat` | Known threat records |
| `threat_indicator` | IP, URL and hash indicators |
| `incident` | Security investigations and response status |
| `security_event` | Observed security events |
| `event_indicator` | Many-to-many event/indicator matches |
| `audit_log` | Incident status-change history |

## DBMS concepts demonstrated

- Relational database design and normalization
- Primary keys, foreign keys and referential integrity
- Composite primary key in `event_indicator`
- Constraints and indexes
- SQL joins and views
- Stored procedures
- Trigger-based audit logging
- Transactions for incident creation and event association
- JDBC connectivity and parameterized database operations

## Correlation logic

The correlation procedure compares the observed event fields against stored threat indicators:

- `source_ip` against IP indicators
- `event_url` against URL indicators
- `file_hash` against hash indicators

New matches are recorded in `event_indicator` without inserting duplicate event/indicator pairs. Events with no current match appear in the unmatched-events view. An unmatched event should not be interpreted as safe; it only means that no match was found against the indicators currently stored in this database.

## Limitations and future improvements

- Add controlled user authentication and secure password-hash verification.
- Add CSV/JSON log import or a controlled SIEM integration for event ingestion.
- Add pagination and richer filtering for large datasets.
- Add role-based authorization for sensitive operations.
- Add automated tests and deployment packaging.
- Add additional IOC types and configurable correlation rules.

## Author

**Parampreet Singh**  
MCA | VIT Vellore

---

This project was developed as an academic DBMS and cybersecurity application to demonstrate how relational database concepts can support threat-intelligence management and security-event investigation.
