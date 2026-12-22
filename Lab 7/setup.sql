-- Lab 7 - Database Setup
-- Run this once in MySQL before launching EmployeeManagementSystem.

CREATE DATABASE IF NOT EXISTS employeesdb;

USE employeesdb;

CREATE TABLE IF NOT EXISTS employees (
    emp_no    VARCHAR(10) PRIMARY KEY,
    emp_name  VARCHAR(50)
);
