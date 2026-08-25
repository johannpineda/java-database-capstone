# Smart Clinic Management System - MySQL Schema Design

## Core tables

### `admins`
| Field | Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| email | VARCHAR(120) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |

### `doctors`
| Field | Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(120) | NOT NULL |
| email | VARCHAR(120) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |
| speciality | VARCHAR(100) | NOT NULL |

### `patients`
| Field | Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(120) | NOT NULL |
| email | VARCHAR(120) | NOT NULL, UNIQUE |
| phone_number | VARCHAR(30) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |

### `doctor_available_times`
| Field | Type | Constraints |
|---|---|---|
| doctor_id | BIGINT | NOT NULL, FOREIGN KEY -> doctors(id) |
| available_time | VARCHAR(20) | NOT NULL |
| PRIMARY KEY | (doctor_id, available_time) | composite |

### `appointments`
| Field | Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| doctor_id | BIGINT | NOT NULL, FOREIGN KEY -> doctors(id) |
| patient_id | BIGINT | NOT NULL, FOREIGN KEY -> patients(id) |
| appointment_time | DATETIME | NOT NULL |
| status | VARCHAR(30) | NOT NULL |

### `prescriptions`
| Field | Type | Constraints |
|---|---|---|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| appointment_id | BIGINT | NOT NULL, FOREIGN KEY -> appointments(id) |
| medicines | TEXT | NOT NULL |
| notes | TEXT | NULL |

## MySQL DDL

```sql
CREATE DATABASE IF NOT EXISTS smart_clinic;
USE smart_clinic;

CREATE TABLE admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE doctors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    speciality VARCHAR(100) NOT NULL
);

CREATE TABLE patients (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone_number VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE doctor_available_times (
    doctor_id BIGINT NOT NULL,
    available_time VARCHAR(20) NOT NULL,
    PRIMARY KEY (doctor_id, available_time),
    CONSTRAINT fk_available_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(id)
        ON DELETE CASCADE
);

CREATE TABLE appointments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    appointment_time DATETIME NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'BOOKED',
    CONSTRAINT fk_appointment_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id) REFERENCES patients(id)
);

CREATE TABLE prescriptions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    appointment_id BIGINT NOT NULL,
    medicines TEXT NOT NULL,
    notes TEXT NULL,
    CONSTRAINT fk_prescription_appointment
        FOREIGN KEY (appointment_id) REFERENCES appointments(id)
        ON DELETE CASCADE
);
```

## Stored procedures

```sql
DELIMITER //

CREATE PROCEDURE GetDailyAppointmentReportByDoctor(IN report_date DATE)
BEGIN
    SELECT d.id AS doctor_id, d.name AS doctor_name,
           COUNT(a.id) AS total_appointments
    FROM doctors d
    LEFT JOIN appointments a
      ON a.doctor_id = d.id
     AND DATE(a.appointment_time) = report_date
    GROUP BY d.id, d.name
    ORDER BY total_appointments DESC, d.name;
END //

CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(IN report_year INT, IN report_month INT)
BEGIN
    SELECT d.id AS doctor_id, d.name AS doctor_name,
           COUNT(DISTINCT a.patient_id) AS unique_patients
    FROM doctors d
    JOIN appointments a ON a.doctor_id = d.id
    WHERE YEAR(a.appointment_time) = report_year
      AND MONTH(a.appointment_time) = report_month
    GROUP BY d.id, d.name
    ORDER BY unique_patients DESC
    LIMIT 1;
END //

CREATE PROCEDURE GetDoctorWithMostPatientsByYear(IN report_year INT)
BEGIN
    SELECT d.id AS doctor_id, d.name AS doctor_name,
           COUNT(DISTINCT a.patient_id) AS unique_patients
    FROM doctors d
    JOIN appointments a ON a.doctor_id = d.id
    WHERE YEAR(a.appointment_time) = report_year
    GROUP BY d.id, d.name
    ORDER BY unique_patients DESC
    LIMIT 1;
END //

DELIMITER ;
```
