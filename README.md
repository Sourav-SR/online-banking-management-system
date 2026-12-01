# Online_banking_transaction
The Online Transaction Mini-Project is a secure and user-friendly web-based application designed to provide users with the ability to manage their finances conveniently and efficiently.

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)](https://maven.apache.org/)

A console-driven **Online Banking Management System** built with **Core Java (JDBC)** and **MySQL** following the **DAO (Data Access Object)** architectural pattern. It supports account creation, deposits, withdrawals, balance inquiries, **ACID-compliant fund transfers**, and transaction history tracking on normalized relational tables.

---

## ✨ Key Features

- **ACID-Compliant Fund Transfers**: Uses explicit JDBC transaction boundaries (`setAutoCommit(false)`, `commit()`, `rollback()`) so debiting the sender, crediting the receiver, and logging the transfer happen atomically.
- **Normalized MySQL Schema**: Separates account state (`BANK`) from immutable transaction records (`TRANSFER`) linked via foreign keys (`fromacno`, `toacno`).
- **DAO Architecture**: Clean separation across `bean` (models), `dao` (SQL access), `service` (CLI workflows), and `util` (connection pooling/helpers & custom `BankException`).
- **Role-Based Portals**:
  - **User Portal**: Create account, deposit, withdraw, check balance, transfer money, view transaction history.
  - **Admin Portal**: Password-protected view of all accounts and system-wide transfer ledger.

---

## 🛠️ Tech Stack

- **Language:** Java 17
- **Database:** MySQL 8 (`mysql-connector-j` via JDBC)
- **Build Tool:** Apache Maven

---

## 🚀 Getting Started

### 1. Set Up MySQL
Run the schema script in MySQL Workbench or CLI:
```bash
mysql -u root -p < schema.sql
```

### 2. Configure Database Credentials (Optional)
Set environment variables (defaults: `jdbc:mysql://localhost:3306/bank`, user `root`, password `password`):
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bank"
$env:DB_USER="root"
$env:DB_PASSWORD="your_password"
```

### 3. Build & Run
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.kce.service.OnlineBankMain"
```