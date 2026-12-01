package com.kce.dao;

import com.kce.bean.TransferBean;
import com.kce.util.BankException;
import com.kce.util.DButil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Random;

public class OnlineTransaction {

    public String getSeqNo() {
        Random r = new Random();
        return String.format("%04d", r.nextInt(10000));
    }

    public boolean validateAcc(String acno) {
        String sql = "SELECT 1 FROM BANK WHERE acno = ?";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, acno);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.err.println("Error validating account: " + e.getMessage());
            return false;
        }
    }

    public double findBal(String acno) {
        String sql = "SELECT balance FROM BANK WHERE acno = ?";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, acno);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching balance: " + e.getMessage());
        }
        return 0.0;
    }

    public void deposit(String acno, double amt) throws Exception {
        String sql = "UPDATE BANK SET balance = balance + ? WHERE acno = ?";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setDouble(1, amt);
            pst.setString(2, acno);
            pst.executeUpdate();
        }
    }

    public void withdraw(String acno, double amt) throws Exception {
        String sql = "UPDATE BANK SET balance = balance - ? WHERE acno = ?";
        try (Connection con = DButil.getDBConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setDouble(1, amt);
            pst.setString(2, acno);
            pst.executeUpdate();
        }
    }

    /**
     * ACID Compliant Fund Transfer:
     * Uses con.setAutoCommit(false) so that if any step fails,
     * the transaction is rolled back and no money is lost.
     */
    public boolean transferMoney(TransferBean t) throws BankException {
        String insertTransferSql = "INSERT INTO TRANSFER (traid, fromacno, toacno, tradate, traamt) VALUES (?, ?, ?, ?, ?)";
        String withdrawSql = "UPDATE BANK SET balance = balance - ? WHERE acno = ?";
        String depositSql = "UPDATE BANK SET balance = balance + ? WHERE acno = ?";

        Connection con = null;
        try {
            con = DButil.getDBConnection();
            con.setAutoCommit(false); // START TRANSACTION

            // 1. Verify Sender has sufficient balance
            double senderBal = findBal(t.getFromacno());
            if (senderBal < t.getAmt()) {
                throw new BankException("INSUFFICIENT BALANCE for transfer.");
            }

            // 2. Insert Transfer Record
            try (PreparedStatement pstTransfer = con.prepareStatement(insertTransferSql)) {
                pstTransfer.setString(1, t.getTraid());
                pstTransfer.setString(2, t.getFromacno());
                pstTransfer.setString(3, t.getToacno());
                pstTransfer.setString(4, t.getDate());
                pstTransfer.setDouble(5, t.getAmt());
                pstTransfer.executeUpdate();
            }

            // 3. Debit Sender
            try (PreparedStatement pstWithdraw = con.prepareStatement(withdrawSql)) {
                pstWithdraw.setDouble(1, t.getAmt());
                pstWithdraw.setString(2, t.getFromacno());
                pstWithdraw.executeUpdate();
            }

            // 4. Credit Receiver
            try (PreparedStatement pstDeposit = con.prepareStatement(depositSql)) {
                pstDeposit.setDouble(1, t.getAmt());
                pstDeposit.setString(2, t.getToacno());
                pstDeposit.executeUpdate();
            }

            con.commit(); // COMMIT TRANSACTION (Both accounts updated atomically)
            return true;

        } catch (Exception e) {
            if (con != null) {
                try {
                    con.rollback(); // ROLLBACK TRANSACTION ON FAILURE
                    System.err.println("Transaction rolled back due to error: " + e.getMessage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            throw new BankException("Transfer failed: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}