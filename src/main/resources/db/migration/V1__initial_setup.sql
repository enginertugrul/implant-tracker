CREATE TABLE admins (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(60) NOT NULL,
    last_login TIMESTAMP,
    created_at DATE NOT NULL
);

CREATE TABLE patients (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    citizen_number BIGINT UNSIGNED UNIQUE NOT NULL,
    full_name VARCHAR(60) NOT NULL,
    phone_number BIGINT NOT NULL
);

CREATE TABLE appointments (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    description VARCHAR(255) NOT NULL,
    record_date DATE NOT NULL,
    doctor_name VARCHAR(50) NOT NULL,
    implant_brand VARCHAR(50) NOT NULL,
    status BOOLEAN NOT NULL,
    scheduled_date DATE NOT NULL,
    patient_id INT UNSIGNED NOT NULL,
    CONSTRAINT fk_appointments_patient
        FOREIGN KEY (patient_id)
        REFERENCES patients(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_appointments_scheduled_date ON appointments(scheduled_date);
CREATE INDEX idx_appointments_record_date ON appointments(record_date);