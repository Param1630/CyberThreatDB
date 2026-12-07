-- CyberThreatDB: stored procedures and trigger
-- Import 01_schema_sample_data_and_views.sql first.
-- MySQL 8.0+

USE cyberthreatdb;

DROP PROCEDURE IF EXISTS sp_correlate_events;
DROP PROCEDURE IF EXISTS sp_update_incident_status;
DROP TRIGGER IF EXISTS trg_incident_status_audit;

DELIMITER $$

CREATE PROCEDURE sp_correlate_events()
BEGIN
    /*
      Rule-based IOC matching:
      - IP indicators match SECURITY_EVENT.source_ip
      - URL indicators match SECURITY_EVENT.event_url
      - HASH indicators match SECURITY_EVENT.file_hash
      Existing event-indicator pairs are not inserted again.
    */
    INSERT INTO event_indicator (event_id, indicator_id, matched_at)
    SELECT e.event_id, ti.indicator_id, CURRENT_TIMESTAMP
    FROM security_event e
    JOIN threat_indicator ti
      ON (
          (UPPER(ti.indicator_type) = 'IP'
              AND e.source_ip = ti.indicator_value)
          OR
          (UPPER(ti.indicator_type) = 'URL'
              AND e.event_url = ti.indicator_value)
          OR
          (UPPER(ti.indicator_type) IN ('HASH', 'FILE HASH')
              AND e.file_hash = ti.indicator_value)
      )
    WHERE NOT EXISTS (
        SELECT 1
        FROM event_indicator ei
        WHERE ei.event_id = e.event_id
          AND ei.indicator_id = ti.indicator_id
    );
END$$

CREATE PROCEDURE sp_update_incident_status(
    IN p_incident_id INT,
    IN p_new_status VARCHAR(20)
)
BEGIN
    IF UPPER(p_new_status) NOT IN ('OPEN', 'INVESTIGATING', 'RESOLVED') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Invalid incident status';
    END IF;

    UPDATE incident
    SET status = UPPER(p_new_status),
        resolved_at = CASE
            WHEN UPPER(p_new_status) = 'RESOLVED' THEN CURRENT_TIMESTAMP
            ELSE NULL
        END
    WHERE incident_id = p_incident_id;
END$$

CREATE TRIGGER trg_incident_status_audit
AFTER UPDATE ON incident
FOR EACH ROW
BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO audit_log (
            incident_id, old_status, new_status, changed_at, remarks
        )
        VALUES (
            NEW.incident_id, OLD.status, NEW.status,
            CURRENT_TIMESTAMP, 'Incident status changed'
        );
    END IF;
END$$

DELIMITER ;
