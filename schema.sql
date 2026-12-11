-- Student registration database. Safe to run more than once: nothing is dropped.
CREATE DATABASE IF NOT EXISTS student_registration CHARACTER SET utf8mb4;
USE student_registration;

CREATE TABLE IF NOT EXISTS students (
    student_id    INT AUTO_INCREMENT PRIMARY KEY,
    reg_no        VARCHAR(20)  NOT NULL UNIQUE,
    full_name     VARCHAR(80)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(15)  NOT NULL,
    date_of_birth DATE         NOT NULL,
    gender        ENUM('MALE','FEMALE') NOT NULL,
    programme     VARCHAR(80)  NOT NULL,
    year_of_study TINYINT      NOT NULL,
    residence     VARCHAR(80)  NULL,
    registered_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
