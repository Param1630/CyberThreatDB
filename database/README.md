# Database scripts

Run the scripts in this order in MySQL Workbench:

1. `01_schema_sample_data_and_views.sql` — creates/uses `cyberthreatdb`, then creates the seven tables, sample data and four views from the project export.
2. `02_procedures_and_triggers.sql` — creates the two stored procedures and the incident-status audit trigger.

The export contains sample records from the development database. Review the records before using this database for anything other than demonstration or coursework.
