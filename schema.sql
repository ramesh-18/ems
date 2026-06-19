-- EMS Database Schema

CREATE DATABASE IF NOT EXISTS ems_db;
USE ems_db;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'MANAGER', 'EMPLOYEE') NOT NULL
);

CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    assigned_by BIGINT,
    assigned_to BIGINT,
    priority ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL,
    status ENUM('OPEN', 'IN_PROGRESS', 'COMPLETED') NOT NULL,
    due_date BIGINT,
    FOREIGN KEY (assigned_by) REFERENCES employees(id) ON DELETE SET NULL,
    FOREIGN KEY (assigned_to) REFERENCES employees(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS task_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    old_status ENUM('OPEN', 'IN_PROGRESS', 'COMPLETED'),
    new_status ENUM('OPEN', 'IN_PROGRESS', 'COMPLETED'),
    changed_by VARCHAR(255),
    timestamp BIGINT NOT NULL,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
);

-- Seed Data
INSERT INTO employees (name, email, password, role) 
VALUES ('Main Admin', 'admin@ems.com', 'admin123', 'ADMIN')
ON DUPLICATE KEY UPDATE email=email;
