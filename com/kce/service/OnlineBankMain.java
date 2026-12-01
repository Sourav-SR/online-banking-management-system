package com.kce.service;

import com.kce.bean.TransferBean;
import com.kce.dao.OnlineTransaction;
import com.kce.util.BankException;
import com.kce.util.DButil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class OnlineBankMain {
    private static long currentAccountNumber = 1234567908L;
    public static final String ADMIN_PASSWORD = System.getenv().getOrDefault("ADMIN_PASS", "repobank@2024");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        OnlineTransaction ot = new OnlineTransaction();

        // Ensure database tables exist on startup
        initDatabase();

        System.out.println("=========================================");
        System.out.println("          WELCOME TO REPO`BANK             ");
        System.out.println("=========================================");
        System.out.println();

        System.out.println("Select Portal:");
        System.out.println("1. Admin Portal");
        System.out.println("2. User Portal");
        System.out.print("Enter choice: ");
        int portalChoice = scanner.nextInt();

        if (portalChoice == 1) {
            // Admin Portal
            System.out.print("Enter admin password: ");
            String inputPass = scanner.next();

            if (inputPass.equals(ADMIN_PASSWORD)) {
                System.out.println("\n--- Admin Menu ---");
                System.out.println("1. View All Accounts");
                System.out.println("2. View All Transactions");
                System.out.print("Enter choice: ");
                int adminChoice = scanner.nextInt();

                if (adminChoice == 1) {
                    displayAllAccounts();
                } else if (adminChoice == 2) {
                    displayAllTransfers();
                } else {
                    System.out.println("INVALID CHOICE");
                }
            } else {
                System.out.println("ACCESS DENIED: WRONG PASSWORD");
            }

        } else if (portalChoice == 2) {
            // User Portal Loop
            int userChoice = 0;
            do {
                System.out.println("\n---------------- User Menu ----------------");
                System.out.println("1. Create Account");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Check Balance");
                System.out.println("5. Transfer Money");
                System.out.println("6. Display Transaction History");
                System.out.println("0. Exit");
                System.out.print("Enter your choice: ");
                userChoice = scanner.nextInt();

                try {
                    switch (userChoice) {
                        case 1 -> {
                            // Create Account
                            System.out.print("Enter account holder name: ");
                            String name = scanner.next();
                            System.out.print("Enter initial deposit balance: ");
                            String balInput = scanner.next();

                            if (balInput.matches("^[0-9]+(\\.[0-9]+)?$")) {
                                double initialBalance = Double.parseDouble(balInput);
                                String newAcc = String.valueOf(currentAccountNumber++);
                                createAccount(newAcc, name, initialBalance);
                                System.out.println("Account created successfully!");
                                System.out.println(">> YOUR ACCOUNT NUMBER: " + newAcc);
                                System.out.println(">> (Please save your account number for future transactions)");
                            } else {
                                throw new BankException("INVALID BALANCE AMOUNT. Please enter a valid number.");
                            }
                        }
                        case 2 -> {
                            // Deposit
                            System.out.print("Enter account number: ");
                            String accNo = scanner.next();
                            if (ot.validateAcc(accNo)) {
                                System.out.print("Enter amount to deposit: ");
                                double amount = scanner.nextDouble();
                                if (amount <= 0) throw new BankException("Deposit amount must be greater than zero.");
                                ot.deposit(accNo, amount);
                                System.out.println("Deposited successfully!");
                                System.out.printf("Updated balance: $%.2f%n", ot.findBal(accNo));
                            } else {
                                throw new BankException("INVALID ACCOUNT NUMBER");
                            }
                        }
                        case 3 -> {
                            // Withdraw
                            System.out.print("Enter account number: ");
                            String accNo = scanner.next();
                            if (ot.validateAcc(accNo)) {
                                System.out.print("Enter amount to withdraw: ");
                                double amount = scanner.nextDouble();
                                double currentBal = ot.findBal(accNo);
                                if (amount <= 0) {
                                    throw new BankException("Withdrawal amount must be greater than zero.");
                                }
                                if (currentBal >= amount) {
                                    ot.withdraw(accNo, amount);
                                    System.out.println("Withdrawal successful!");
                                    System.out.printf("Updated balance: $%.2f%n", ot.findBal(accNo));
                                } else {
                                    throw new BankException("INSUFFICIENT BALANCE. Current balance: $" + currentBal);
                                }
                            } else {
                                throw new BankException("INVALID ACCOUNT NUMBER");
                            }
                        }
                        case 4 -> {
                            // Check Balance
                            System.out.print("Enter account number: ");
                            String accNo = scanner.next();
                            if (ot.validateAcc(accNo)) {
                                System.out.printf("Your current balance is: $%.2f%n", ot.findBal(accNo));
                            } else {
                                throw new BankException("INVALID ACCOUNT NUMBER");
                            }
                        }
                        case 5 -> {
                            // Fund Transfer (ACID Compliant)
                            System.out.print("Enter YOUR account number: ");
                            String fromAcc = scanner.next();
                            if (!ot.validateAcc(fromAcc)) throw new BankException("SENDER ACCOUNT NUMBER INVALID");

                            System.out.print("Enter BENEFICIARY account number: ");
                            String toAcc = scanner.next();
                            if (!ot.validateAcc(toAcc)) throw new BankException("BENEFICIARY ACCOUNT NUMBER INVALID");

                            if (fromAcc.equals(toAcc)) throw new BankException("Cannot transfer to the same account.");

                            System.out.print("Enter amount to transfer: ");
                            double transferAmt = scanner.nextDouble();

                            if (transferAmt <= 0) throw new BankException("Transfer amount must be greater than zero.");

                            String traId = ot.getSeqNo();
                            String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

                            TransferBean transferBean = new TransferBean(traId, fromAcc, toAcc, dateStr, transferAmt);
                            ot.transferMoney(transferBean);

                            System.out.println("\n>> FUND TRANSFER SUCCESSFUL! [Txn ID: " + traId + "]");
                            System.out.printf("Your new balance is: $%.2f%n", ot.findBal(fromAcc));
                        }
                        case 6 -> {
                            // Transaction History for Account
                            System.out.print("Enter account number to view history: ");
                            String accNo = scanner.next();
                            if (ot.validateAcc(accNo)) {
                                displayAccountHistory(accNo);
                            } else {
                                throw new BankException("INVALID ACCOUNT NUMBER");
                            }
                        }
                        case 0 -> System.out.println("Exiting banking portal. Have a nice day!");
                        default -> System.out.println("Invalid option. Please choose between 0 and 6.");
                    }
                } catch (BankException e) {
                    System.err.println("BANK ERROR: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("SYSTEM ERROR: " + e.getMessage());
                }
            } while (userChoice != 0);
        } else {
            System.out.println("INVALID CHOICE.");
        }

        System.out.println("\nThank you for banking with NK Bank!");
        scanner.close();
    }

    private static void initDatabase() {
        String createBankTable = """
                CREATE TABLE IF NOT EXISTS BANK (
                    acno VARCHAR(15) PRIMARY KEY,
                    custname VARCHAR(50) NOT NULL,
                    balance DOUBLE NOT NULL DEFAULT 0.0
                )
                """;
        String createTransferTable = """
                CREATE TABLE IF NOT EXISTS TRANSFER (
                    traid VARCHAR(10) PRIMARY KEY,
                    fromacno VARCHAR(15) NOT NULL,
                    toacno VARCHAR(15) NOT NULL,
                    tradate VARCHAR(25) NOT NULL,
                    traamt DOUBLE NOT NULL
                )
                """;
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst1 = con.prepareStatement(createBankTable);
             PreparedStatement pst2 = con.prepareStatement(createTransferTable)) {
            pst1.executeUpdate();
            pst2.executeUpdate();
        } catch (Exception e) {
            System.err.println("Database auto-init note: " + e.getMessage());
        }
    }

    private static void createAccount(String acno, String name, double balance) throws Exception {
        String sql = "INSERT INTO BANK (acno, custname, balance) VALUES (?, ?, ?)";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, acno);
            pst.setString(2, name);
            pst.setDouble(3, balance);
            pst.executeUpdate();
        }
    }

    private static void displayAllAccounts() {
        String sql = "SELECT * FROM BANK";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            System.out.println("---------------------------------------------------------");
            System.out.printf("%-15s | %-20s | %-12s%n", "ACCOUNT NO", "NAME", "BALANCE");
            System.out.println("----------------|----------------------|-----------------");
            while (rs.next()) {
                System.out.printf("%-15s | %-20s | $%-12.2f%n",
                        rs.getString("acno"), rs.getString("custname"), rs.getDouble("balance"));
            }
            System.out.println("---------------------------------------------------------");
        } catch (Exception e) {
            System.err.println("Error fetching accounts: " + e.getMessage());
        }
    }

    private static void displayAllTransfers() {
        String sql = "SELECT * FROM TRANSFER";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            System.out.println("-----------------------------------------------------------------------------------");
            System.out.printf("%-8s | %-12s | %-12s | %-20s | %-10s%n", "TXN ID", "FROM ACC", "TO ACC", "DATE", "AMOUNT");
            System.out.println("---------|--------------|--------------|----------------------|-------------");
            while (rs.next()) {
                System.out.printf("%-8s | %-12s | %-12s | %-20s | $%-10.2f%n",
                        rs.getString("traid"), rs.getString("fromacno"), rs.getString("toacno"),
                        rs.getString("tradate"), rs.getDouble("traamt"));
            }
            System.out.println("-----------------------------------------------------------------------------------");
        } catch (Exception e) {
            System.err.println("Error fetching transfers: " + e.getMessage());
        }
    }

    private static void displayAccountHistory(String accNo) {
        String sql = "SELECT * FROM TRANSFER WHERE fromacno = ? OR toacno = ? ORDER BY tradate DESC";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, accNo);
            pst.setString(2, accNo);
            try (ResultSet rs = pst.executeQuery()) {
                System.out.println("-----------------------------------------------------------------------------------");
                System.out.printf("%-8s | %-12s | %-12s | %-20s | %-10s%n", "TXN ID", "FROM ACC", "TO ACC", "DATE", "AMOUNT");
                System.out.println("---------|--------------|--------------|----------------------|-------------");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-8s | %-12s | %-12s | %-20s | $%-10.2f%n",
                            rs.getString("traid"), rs.getString("fromacno"), rs.getString("toacno"),
                            rs.getString("tradate"), rs.getDouble("traamt"));
                }
                if (!found) {
                    System.out.println("No transaction records found for this account.");
                }
                System.out.println("-----------------------------------------------------------------------------------");
            }
        } catch (Exception e) {
            System.err.println("Error fetching history: " + e.getMessage());
        }
    }
}