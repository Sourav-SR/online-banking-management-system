-- Database Schema for Online Banking System
CREATE DATABASE IF NOT EXISTS bank;
USE bank;

-- 1. Accounts Table
CREATE TABLE IF NOT EXISTS BANK (
    acno VARCHAR(15) PRIMARY KEY,
    custname VARCHAR(50) NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00
);

-- 2. Fund Transfer & Transaction Audit Table
CREATE TABLE IF NOT EXISTS TRANSFER (
    traid VARCHAR(10) PRIMARY KEY,
    fromacno VARCHAR(15) NOT NULL,
    toacno VARCHAR(15) NOT NULL,
    tradate VARCHAR(20) NOT NULL,
    traamt DECIMAL(15, 2) NOT NULL,
    FOREIGN KEY (fromacno) REFERENCES BANK(acno),
    FOREIGN KEY (toacno) REFERENCES BANK(acno)
);