-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: cyberthreatdb
-- ------------------------------------------------------
CREATE DATABASE IF NOT EXISTS cyberthreatdb;
USE cyberthreatdb;

-- Server version	8.0.42

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `audit_id` int NOT NULL AUTO_INCREMENT,
  `incident_id` int NOT NULL,
  `old_status` varchar(20) NOT NULL,
  `new_status` varchar(20) NOT NULL,
  `changed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `remarks` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`audit_id`),
  KEY `fk_audit_incident` (`incident_id`),
  CONSTRAINT `fk_audit_incident` FOREIGN KEY (`incident_id`) REFERENCES `incident` (`incident_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT INTO `audit_log` VALUES (1,2,'OPEN','INVESTIGATING','2026-10-17 20:37:17','Incident status changed'),(2,2,'INVESTIGATING','RESOLVED','2026-10-17 20:37:50','Incident status changed'),(4,6,'OPEN','INVESTIGATING','2026-10-17 22:49:47','Incident status changed'),(5,7,'OPEN','RESOLVED','2026-10-17 23:22:45','Incident status changed'),(6,8,'OPEN','RESOLVED','2026-10-20 21:38:27','Incident status changed'),(7,4,'OPEN','INVESTIGATING','2026-10-27 14:32:02','Incident status changed'),(8,9,'OPEN','INVESTIGATING','2026-12-07 19:49:16','Incident status changed'),(9,9,'INVESTIGATING','RESOLVED','2026-12-07 20:02:08','Incident status changed');
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `event_indicator`
--

DROP TABLE IF EXISTS `event_indicator`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `event_indicator` (
  `event_id` int NOT NULL,
  `indicator_id` int NOT NULL,
  `matched_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`event_id`,`indicator_id`),
  KEY `fk_event_indicator_indicator` (`indicator_id`),
  CONSTRAINT `fk_event_indicator_event` FOREIGN KEY (`event_id`) REFERENCES `security_event` (`event_id`),
  CONSTRAINT `fk_event_indicator_indicator` FOREIGN KEY (`indicator_id`) REFERENCES `threat_indicator` (`indicator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `event_indicator`
--

LOCK TABLES `event_indicator` WRITE;
/*!40000 ALTER TABLE `event_indicator` DISABLE KEYS */;
INSERT INTO `event_indicator` VALUES (1,1,'2026-09-18 14:46:25'),(2,2,'2026-09-18 14:46:25'),(7,7,'2026-09-18 14:46:25'),(9,9,'2026-09-18 14:46:25'),(11,11,'2026-10-10 23:42:59'),(12,12,'2026-10-10 23:42:59'),(13,17,'2026-10-10 23:42:59'),(14,18,'2026-10-10 23:42:59'),(15,20,'2026-10-10 23:42:59'),(16,13,'2026-10-10 23:42:59'),(17,14,'2026-10-10 23:42:59'),(18,19,'2026-10-10 23:42:59'),(19,25,'2026-10-10 23:42:59'),(21,15,'2026-10-10 23:42:59'),(22,16,'2026-10-10 23:42:59'),(23,22,'2026-10-10 23:42:59'),(24,23,'2026-10-10 23:42:59'),(31,1,'2026-10-17 23:01:49'),(32,9,'2026-10-21 12:31:03'),(33,4,'2026-10-27 14:30:43'),(35,6,'2026-10-27 15:03:11'),(36,5,'2026-12-07 19:49:27'),(37,15,'2026-12-07 20:01:40');
/*!40000 ALTER TABLE `event_indicator` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `incident`
--

DROP TABLE IF EXISTS `incident`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `incident` (
  `incident_id` int NOT NULL AUTO_INCREMENT,
  `threat_id` int NOT NULL,
  `user_id` int NOT NULL,
  `incident_title` varchar(150) NOT NULL,
  `severity` varchar(20) NOT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `resolved_at` datetime DEFAULT NULL,
  `remarks` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`incident_id`),
  KEY `fk_incident_threat` (`threat_id`),
  KEY `fk_incident_user` (`user_id`),
  KEY `idx_incident_status` (`status`),
  CONSTRAINT `fk_incident_threat` FOREIGN KEY (`threat_id`) REFERENCES `threat` (`threat_id`),
  CONSTRAINT `fk_incident_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `chk_incident_severity` CHECK ((`severity` in (_utf8mb4'LOW',_utf8mb4'MEDIUM',_utf8mb4'HIGH',_utf8mb4'CRITICAL'))),
  CONSTRAINT `chk_incident_status` CHECK ((`status` in (_utf8mb4'OPEN',_utf8mb4'INVESTIGATING',_utf8mb4'RESOLVED')))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `incident`
--

LOCK TABLES `incident` WRITE;
/*!40000 ALTER TABLE `incident` DISABLE KEYS */;
INSERT INTO `incident` VALUES (1,1,2,'Multiple Failed SSH Login Attempts','HIGH','INVESTIGATING','2026-09-18 14:40:14',NULL,'Repeated SSH authentication failures detected from suspicious IP addresses.'),(2,2,2,'Credential Phishing Campaign Detected','HIGH','RESOLVED','2026-09-18 14:40:14','2026-10-17 20:37:50','Suspicious URLs indicate a possible credential theft campaign.'),(3,3,3,'Possible Ransomware Infection','CRITICAL','INVESTIGATING','2026-09-18 14:40:14',NULL,'Malware hash detected on a potentially compromised endpoint.'),(4,4,3,'Web Application SQL Injection Attempt','HIGH','INVESTIGATING','2026-09-18 14:40:14',NULL,'Suspicious SQL payload activity detected against the web application.'),(5,5,1,'Malware Command and Control Communication','CRITICAL','RESOLVED','2026-09-18 14:40:14',NULL,'Communication with a known malicious server was detected and investigated.'),(6,1,2,'Multiple logins','MEDIUM','INVESTIGATING','2026-10-17 22:49:14',NULL,NULL),(7,4,3,'Investigation: SSH Login Success (Event 26)','LOW','RESOLVED','2026-10-17 23:22:31','2026-10-17 23:22:45','Created after reviewing security event 26. Event type: SSH Login Success; Source IP: 192.168.1.81'),(8,1,2,'Investigation: SSH Login Failure (Event 31)','MEDIUM','RESOLVED','2026-10-20 21:38:11','2026-10-20 21:38:27','Created after reviewing security event 31. Event type: SSH Login Failure; Source IP: 185.220.101.10'),(9,3,3,'Investigation: ransomware (Event 36)','LOW','RESOLVED','2026-12-07 19:48:55','2026-12-07 20:02:08','Created after reviewing security event 36. Event type: ransomware; Source IP: null');
/*!40000 ALTER TABLE `incident` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_incident_status_audit` AFTER UPDATE ON `incident` FOR EACH ROW BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO AUDIT_LOG
            (incident_id, old_status, new_status, remarks)
        VALUES
            (
                NEW.incident_id,
                OLD.status,
                NEW.status,
                'Incident status changed'
            );
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `security_event`
--

DROP TABLE IF EXISTS `security_event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `security_event` (
  `event_id` int NOT NULL AUTO_INCREMENT,
  `incident_id` int DEFAULT NULL,
  `event_type` varchar(50) NOT NULL,
  `source_ip` varchar(45) DEFAULT NULL,
  `destination_ip` varchar(45) DEFAULT NULL,
  `source_port` int DEFAULT NULL,
  `destination_port` int DEFAULT NULL,
  `event_time` datetime NOT NULL,
  `severity` varchar(20) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `event_url` varchar(255) DEFAULT NULL,
  `file_hash` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `fk_event_incident` (`incident_id`),
  CONSTRAINT `fk_event_incident` FOREIGN KEY (`incident_id`) REFERENCES `incident` (`incident_id`),
  CONSTRAINT `chk_event_severity` CHECK ((`severity` in (_utf8mb4'LOW',_utf8mb4'MEDIUM',_utf8mb4'HIGH',_utf8mb4'CRITICAL')))
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `security_event`
--

LOCK TABLES `security_event` WRITE;
/*!40000 ALTER TABLE `security_event` DISABLE KEYS */;
INSERT INTO `security_event` VALUES (1,1,'SSH Login Failure','185.220.101.10','192.168.1.10',54321,22,'2026-09-18 09:15:00','HIGH','Multiple failed SSH login attempts detected.',NULL,NULL),(2,1,'SSH Login Failure','185.220.101.25','192.168.1.10',54322,22,'2026-09-18 09:18:00','HIGH','Repeated failed SSH authentication from suspicious source.',NULL,NULL),(3,2,'Phishing URL Access','192.168.1.25','10.0.0.10',50120,443,'2026-09-18 10:05:00','HIGH','User accessed a suspicious phishing URL.',NULL,NULL),(5,3,'Malware Detection','192.168.1.40','192.168.1.1',45000,445,'2026-09-18 11:20:00','CRITICAL','Known ransomware file hash detected on endpoint.',NULL,NULL),(6,3,'Malware Detection','192.168.1.41','192.168.1.1',45001,445,'2026-09-18 11:25:00','CRITICAL','Potential ransomware activity detected.',NULL,NULL),(7,4,'SQL Injection Attempt','203.0.113.50','192.168.1.50',52000,443,'2026-09-18 12:10:00','HIGH','Possible SQL injection payload detected.',NULL,NULL),(8,4,'Web Request','192.168.1.60','192.168.1.50',52001,443,'2026-09-18 12:20:00','MEDIUM','Suspicious web request observed.',NULL,NULL),(9,NULL,'Network Connection','198.51.100.25','192.168.1.70',53000,443,'2026-09-18 13:05:00','CRITICAL','Outbound connection to suspicious external server.',NULL,NULL),(10,NULL,'SSH Login Success','192.168.1.80','192.168.1.10',53100,22,'2026-09-18 13:30:00','LOW','Successful SSH login from internal network.',NULL,NULL),(11,NULL,'SSH Login Failure','203.0.113.10','192.168.1.15',54001,22,'2026-10-10 09:00:00','HIGH','Repeated SSH login failures from a known CTI indicator.',NULL,NULL),(12,NULL,'SSH Login Failure','203.0.113.20','192.168.1.16',54002,22,'2026-10-10 09:05:00','HIGH','Suspicious SSH authentication attempts.',NULL,NULL),(13,7,'Web Attack','203.0.113.60','192.168.1.50',54003,443,'2026-10-10 09:10:00','HIGH','Suspicious web activity from a tracked indicator.',NULL,NULL),(14,NULL,'Web Attack','203.0.113.70','192.168.1.51',54004,443,'2026-10-10 09:15:00','MEDIUM','Possible web application probing.',NULL,NULL),(15,NULL,'Network Connection','198.51.100.40','192.168.1.70',54005,443,'2026-10-10 09:20:00','CRITICAL','Outbound connection from an IP listed in CTI.',NULL,NULL),(16,NULL,'Phishing URL Access','192.168.1.21','10.0.0.10',54101,443,'2026-10-10 09:25:00','HIGH','Browser accessed a URL tracked in threat intelligence.','http://login-security-example.test',NULL),(17,NULL,'Phishing URL Access','192.168.1.22','10.0.0.10',54102,443,'2026-10-10 09:30:00','HIGH','Potential credential harvesting URL accessed.','http://verify-account-example.test',NULL),(18,NULL,'Web Request','192.168.1.23','192.168.1.50',54103,443,'2026-10-10 09:35:00','MEDIUM','Request to a URL tracked for web attack activity.','http://webapp-example.test/search',NULL),(19,NULL,'Phishing URL Access','192.168.1.24','10.0.0.10',54104,443,'2026-10-10 09:40:00','HIGH','Suspicious password reset URL accessed.','http://password-reset-example.test',NULL),(20,NULL,'Web Request','192.168.1.25','192.168.1.50',54105,443,'2026-10-10 09:45:00','LOW','Request to an unlisted example URL.','http://ordinary-site.example/home',NULL),(21,5,'Malware Detection','192.168.1.31','192.168.1.1',54201,445,'2026-10-10 09:50:00','CRITICAL','File hash matched a ransomware CTI indicator.',NULL,'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa'),(22,NULL,'Malware Detection','192.168.1.32','192.168.1.1',54202,445,'2026-10-10 09:55:00','CRITICAL','Potential ransomware file identified.',NULL,'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb'),(23,5,'Malware Detection','192.168.1.33','192.168.1.1',54203,445,'2026-10-10 10:00:00','CRITICAL','File hash matched a malware command-and-control threat indicator.',NULL,'cccccccccccccccccccccccccccccccc'),(24,NULL,'Malware Detection','192.168.1.34','192.168.1.1',54204,445,'2026-10-10 10:05:00','HIGH','Suspicious file hash identified on a test endpoint.',NULL,'dddddddddddddddddddddddddddddddd'),(25,NULL,'File Scan','192.168.1.35','192.168.1.1',54205,445,'2026-10-10 10:10:00','MEDIUM','File scanned but its hash is not present in the CTI dataset.',NULL,'eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee'),(26,7,'SSH Login Success','192.168.1.81','192.168.1.10',54301,22,'2026-10-10 10:15:00','LOW','Successful login from an unlisted source.',NULL,NULL),(27,NULL,'DNS Query','192.168.1.82','192.168.1.1',54302,53,'2026-10-10 10:20:00','LOW','Routine DNS query with no matching indicator.',NULL,NULL),(28,NULL,'Network Connection','192.168.1.83','192.168.1.90',54303,443,'2026-10-10 10:25:00','MEDIUM','Connection to an unlisted example destination.',NULL,NULL),(29,NULL,'Web Request','192.168.1.84','192.168.1.50',54304,443,'2026-10-10 10:30:00','LOW','Ordinary test web request.','http://normal-site.example/index',NULL),(30,NULL,'SSH Login Failure','192.168.1.85','192.168.1.10',54305,22,'2026-10-10 10:35:00','MEDIUM','Failed SSH login from a source absent from the CTI dataset.',NULL,NULL),(31,1,'SSH Login Failure','185.220.101.10','192.168.1.100',NULL,NULL,'2026-10-17 23:01:33','HIGH','Repeated failed SSH login attempts from a source IP present in the threat intelligence database.',NULL,NULL),(32,NULL,'Malware command and control','198.51.100.25',NULL,NULL,NULL,'2026-10-21 12:30:55','MEDIUM',NULL,NULL,NULL),(33,NULL,'Correlation event',NULL,NULL,NULL,NULL,'2026-10-27 14:30:37','LOW',NULL,'http://account-verify-example.com',NULL),(34,NULL,'SSH login failure','192.165.3.5','127.0.0.1',NULL,NULL,'2026-10-27 15:01:47','HIGH','example event',NULL,NULL),(35,NULL,'ransomware',NULL,NULL,NULL,NULL,'2026-10-27 15:03:05','LOW',NULL,NULL,'098f6bcd4621d373cade4e832627b4f6'),(36,9,'ransomware',NULL,NULL,NULL,NULL,'2026-12-07 19:48:27','MEDIUM',NULL,NULL,'5d41402abc4b2a76b9719d911017c592'),(37,NULL,'ransomware',NULL,NULL,NULL,NULL,'2026-12-07 20:01:24','HIGH',NULL,NULL,'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa');
/*!40000 ALTER TABLE `security_event` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `threat`
--

DROP TABLE IF EXISTS `threat`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `threat` (
  `threat_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `threat_name` varchar(100) NOT NULL,
  `threat_type` varchar(50) NOT NULL,
  `severity` varchar(20) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`threat_id`),
  KEY `fk_threat_user` (`user_id`),
  CONSTRAINT `fk_threat_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `threat`
--

LOCK TABLES `threat` WRITE;
/*!40000 ALTER TABLE `threat` DISABLE KEYS */;
INSERT INTO `threat` VALUES (1,2,'Brute Force SSH Attack','Brute Force','HIGH','Repeated failed SSH login attempts from a suspicious source.','2026-09-18 14:31:23'),(2,2,'Phishing Campaign','Phishing','HIGH','Malicious emails designed to steal user credentials.','2026-09-18 14:31:23'),(3,3,'Ransomware Activity','Ransomware','CRITICAL','Malware activity indicating possible file encryption and system compromise.','2026-09-18 14:31:23'),(4,3,'SQL Injection Attempt','Web Attack','HIGH','Malicious SQL input detected against a web application.','2026-09-18 14:31:23'),(5,1,'Malware Command and Control','Malware','CRITICAL','Network communication detected with a known malicious command and control server.','2026-09-18 14:31:23'),(6,2,'Spam email','Phishing','MEDIUM','Spam email with virus','2026-10-17 21:01:45');
/*!40000 ALTER TABLE `threat` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `threat_indicator`
--

DROP TABLE IF EXISTS `threat_indicator`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `threat_indicator` (
  `indicator_id` int NOT NULL AUTO_INCREMENT,
  `threat_id` int NOT NULL,
  `indicator_type` varchar(30) NOT NULL,
  `indicator_value` varchar(255) NOT NULL,
  `confidence` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`indicator_id`),
  KEY `fk_indicator_threat` (`threat_id`),
  CONSTRAINT `fk_indicator_threat` FOREIGN KEY (`threat_id`) REFERENCES `threat` (`threat_id`),
  CONSTRAINT `chk_indicator_confidence` CHECK ((`confidence` between 0 and 100))
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `threat_indicator`
--

LOCK TABLES `threat_indicator` WRITE;
/*!40000 ALTER TABLE `threat_indicator` DISABLE KEYS */;
INSERT INTO `threat_indicator` VALUES (1,1,'IP','185.220.101.10',95,'2026-09-18 14:36:16'),(2,1,'IP','185.220.101.25',90,'2026-09-18 14:36:16'),(3,2,'URL','http://secure-login-example.com',85,'2026-09-18 14:36:16'),(4,2,'URL','http://account-verify-example.com',90,'2026-09-18 14:36:16'),(5,3,'HASH','5d41402abc4b2a76b9719d911017c592',98,'2026-09-18 14:36:16'),(6,3,'HASH','098f6bcd4621d373cade4e832627b4f6',95,'2026-09-18 14:36:16'),(7,4,'IP','203.0.113.50',88,'2026-09-18 14:36:16'),(8,4,'URL','http://example-webapp.com/login',82,'2026-09-18 14:36:16'),(9,5,'IP','198.51.100.25',97,'2026-09-18 14:36:16'),(10,5,'HASH','e10adc3949ba59abbe56e057f20f883e',96,'2026-09-18 14:36:16'),(11,1,'IP','203.0.113.10',91,'2026-10-06 23:56:25'),(12,1,'IP','203.0.113.20',87,'2026-10-06 23:56:25'),(13,2,'URL','http://login-security-example.test',89,'2026-10-06 23:56:25'),(14,2,'URL','http://verify-account-example.test',92,'2026-10-06 23:56:25'),(15,3,'HASH','aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',97,'2026-10-06 23:56:25'),(16,3,'HASH','bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb',94,'2026-10-06 23:56:25'),(17,4,'IP','203.0.113.60',86,'2026-10-06 23:56:25'),(18,4,'IP','203.0.113.70',84,'2026-10-06 23:56:25'),(19,4,'URL','http://webapp-example.test/search',80,'2026-10-06 23:56:25'),(20,5,'IP','198.51.100.40',93,'2026-10-06 23:56:25'),(21,5,'IP','198.51.100.50',91,'2026-10-06 23:56:25'),(22,5,'HASH','cccccccccccccccccccccccccccccccc',96,'2026-10-06 23:56:25'),(23,5,'HASH','dddddddddddddddddddddddddddddddd',94,'2026-10-06 23:56:25'),(24,1,'IP','198.51.100.60',88,'2026-10-06 23:56:25'),(25,2,'URL','http://password-reset-example.test',87,'2026-10-06 23:56:25'),(26,1,'IP','183.101.557.233',70,'2026-10-17 21:03:15');
/*!40000 ALTER TABLE `threat_indicator` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uq_user_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin','hash_admin_123','ADMIN'),(2,'analyst1','hash_analyst_123','ANALYST'),(3,'analyst2','hash_analyst_456','ANALYST'),(4,'viewer1','hash_viewer_123','VIEWER');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `vw_cti_correlation_analysis`
--

DROP TABLE IF EXISTS `vw_cti_correlation_analysis`;
/*!50001 DROP VIEW IF EXISTS `vw_cti_correlation_analysis`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_cti_correlation_analysis` AS SELECT 
 1 AS `event_id`,
 1 AS `event_type`,
 1 AS `source_ip`,
 1 AS `event_url`,
 1 AS `file_hash`,
 1 AS `event_time`,
 1 AS `event_severity`,
 1 AS `indicator_type`,
 1 AS `matched_indicator`,
 1 AS `confidence`,
 1 AS `threat_name`,
 1 AS `threat_severity`,
 1 AS `incident_title`,
 1 AS `incident_status`,
 1 AS `matched_at`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_incident_summary`
--

DROP TABLE IF EXISTS `vw_incident_summary`;
/*!50001 DROP VIEW IF EXISTS `vw_incident_summary`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_incident_summary` AS SELECT 
 1 AS `incident_id`,
 1 AS `incident_title`,
 1 AS `threat_name`,
 1 AS `threat_type`,
 1 AS `severity`,
 1 AS `status`,
 1 AS `investigator`,
 1 AS `created_at`,
 1 AS `resolved_at`,
 1 AS `remarks`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_threat_event_correlation`
--

DROP TABLE IF EXISTS `vw_threat_event_correlation`;
/*!50001 DROP VIEW IF EXISTS `vw_threat_event_correlation`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_threat_event_correlation` AS SELECT 
 1 AS `event_id`,
 1 AS `event_type`,
 1 AS `source_ip`,
 1 AS `event_time`,
 1 AS `event_severity`,
 1 AS `threat_name`,
 1 AS `threat_type`,
 1 AS `threat_severity`,
 1 AS `incident_title`,
 1 AS `incident_status`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `vw_unmatched_security_events`
--

DROP TABLE IF EXISTS `vw_unmatched_security_events`;
/*!50001 DROP VIEW IF EXISTS `vw_unmatched_security_events`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_unmatched_security_events` AS SELECT 
 1 AS `event_id`,
 1 AS `event_type`,
 1 AS `source_ip`,
 1 AS `event_url`,
 1 AS `file_hash`,
 1 AS `event_time`,
 1 AS `severity`,
 1 AS `description`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping routines for database 'cyberthreatdb'
--
/*!50003 DROP PROCEDURE IF EXISTS `sp_correlate_events` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_correlate_events`()
BEGIN
    INSERT INTO EVENT_INDICATOR
        (event_id, indicator_id, matched_at)
    SELECT
        e.event_id,
        ti.indicator_id,
        CURRENT_TIMESTAMP
    FROM SECURITY_EVENT e
    JOIN THREAT_INDICATOR ti
        ON (
            ti.indicator_type = 'IP'
            AND e.source_ip = ti.indicator_value
        )
        OR (
            ti.indicator_type = 'URL'
            AND e.event_url = ti.indicator_value
        )
        OR (
            ti.indicator_type = 'HASH'
            AND e.file_hash = ti.indicator_value
        )
    WHERE NOT EXISTS (
        SELECT 1
        FROM EVENT_INDICATOR ei
        WHERE ei.event_id = e.event_id
          AND ei.indicator_id = ti.indicator_id
    );
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `sp_update_incident_status` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_update_incident_status`(
    IN p_incident_id INT,
    IN p_new_status VARCHAR(20)
)
BEGIN
    UPDATE INCIDENT
    SET status = p_new_status,
        resolved_at = CASE
            WHEN p_new_status = 'RESOLVED' THEN CURRENT_TIMESTAMP
            ELSE NULL
        END
    WHERE incident_id = p_incident_id;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Final view structure for view `vw_cti_correlation_analysis`
--

/*!50001 DROP VIEW IF EXISTS `vw_cti_correlation_analysis`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_cti_correlation_analysis` AS select `e`.`event_id` AS `event_id`,`e`.`event_type` AS `event_type`,`e`.`source_ip` AS `source_ip`,`e`.`event_url` AS `event_url`,`e`.`file_hash` AS `file_hash`,`e`.`event_time` AS `event_time`,`e`.`severity` AS `event_severity`,`ti`.`indicator_type` AS `indicator_type`,`ti`.`indicator_value` AS `matched_indicator`,`ti`.`confidence` AS `confidence`,`t`.`threat_name` AS `threat_name`,`t`.`severity` AS `threat_severity`,`i`.`incident_title` AS `incident_title`,`i`.`status` AS `incident_status`,`ei`.`matched_at` AS `matched_at` from ((((`event_indicator` `ei` join `security_event` `e` on((`ei`.`event_id` = `e`.`event_id`))) join `threat_indicator` `ti` on((`ei`.`indicator_id` = `ti`.`indicator_id`))) join `threat` `t` on((`ti`.`threat_id` = `t`.`threat_id`))) left join `incident` `i` on((`e`.`incident_id` = `i`.`incident_id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_incident_summary`
--

/*!50001 DROP VIEW IF EXISTS `vw_incident_summary`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_incident_summary` AS select `i`.`incident_id` AS `incident_id`,`i`.`incident_title` AS `incident_title`,`t`.`threat_name` AS `threat_name`,`t`.`threat_type` AS `threat_type`,`i`.`severity` AS `severity`,`i`.`status` AS `status`,`u`.`username` AS `investigator`,`i`.`created_at` AS `created_at`,`i`.`resolved_at` AS `resolved_at`,`i`.`remarks` AS `remarks` from ((`incident` `i` join `threat` `t` on((`i`.`threat_id` = `t`.`threat_id`))) join `user` `u` on((`i`.`user_id` = `u`.`user_id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_threat_event_correlation`
--

/*!50001 DROP VIEW IF EXISTS `vw_threat_event_correlation`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_threat_event_correlation` AS select `e`.`event_id` AS `event_id`,`e`.`event_type` AS `event_type`,`e`.`source_ip` AS `source_ip`,`e`.`event_time` AS `event_time`,`e`.`severity` AS `event_severity`,`t`.`threat_name` AS `threat_name`,`t`.`threat_type` AS `threat_type`,`t`.`severity` AS `threat_severity`,`i`.`incident_title` AS `incident_title`,`i`.`status` AS `incident_status` from ((((`security_event` `e` join `event_indicator` `ei` on((`e`.`event_id` = `ei`.`event_id`))) join `threat_indicator` `ti` on((`ei`.`indicator_id` = `ti`.`indicator_id`))) join `threat` `t` on((`ti`.`threat_id` = `t`.`threat_id`))) left join `incident` `i` on((`e`.`incident_id` = `i`.`incident_id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `vw_unmatched_security_events`
--

/*!50001 DROP VIEW IF EXISTS `vw_unmatched_security_events`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_unmatched_security_events` AS select `e`.`event_id` AS `event_id`,`e`.`event_type` AS `event_type`,`e`.`source_ip` AS `source_ip`,`e`.`event_url` AS `event_url`,`e`.`file_hash` AS `file_hash`,`e`.`event_time` AS `event_time`,`e`.`severity` AS `severity`,`e`.`description` AS `description` from `security_event` `e` where exists(select 1 from `event_indicator` `ei` where (`ei`.`event_id` = `e`.`event_id`)) is false */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-07 20:22:07
