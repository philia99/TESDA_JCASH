package com.jcash.service;

import com.jcash.model.Transaction;
import com.jcash.util.DateUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class TransactionService extends BaseService {



    public boolean saveTransaction(Transaction tx) {
        String sql = "INSERT INTO transactions (user_id, type, amount, details, transaction_date) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt      (1, tx.getUserId());
            stmt.setString   (2, tx.getType());
            stmt.setDouble   (3, tx.getAmount());
            stmt.setString   (4, tx.getDetails());
            stmt.setTimestamp(5, Timestamp.valueOf(tx.getTransactionDate()));

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) tx.setId(keys.getInt(1));
                return true;
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] Failed to save transaction: " + e.getMessage());
        }

        return false;
    }


    public List<Transaction> getTransactionsByUserId(int userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY transaction_date DESC";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("details"),
                        rs.getTimestamp("transaction_date").toLocalDateTime()
                ));
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] Failed to load transactions: " + e.getMessage());
        }

        return list;
    }



    public void showTransactionLogs(int userId, String fullName) {
        List<Transaction> list = getTransactionsByUserId(userId);

        printDivider();
        System.out.println("         Transaction History");
        System.out.printf ("  Account : %s%n", fullName);
        printDivider();
        System.out.printf("  %-3s %-16s %-13s %s%n", "#", "Type", "Amount (PHP)", "Date & Time");
        printDivider();

        if (list.isEmpty()) {
            System.out.println("  No transactions found.");
        } else {
            int count = 1;
            for (Transaction tx : list) {
                System.out.printf("  %-3d %-16s %13.2f  %s%n",
                        count,
                        tx.getTypeLabel(),
                        tx.getAmount(),
                        DateUtil.formatDisplay(tx.getTransactionDate())
                );
                if (tx.getDetails() != null && !tx.getDetails().isEmpty()) {
                    System.out.printf("      > %s%n", tx.getDetails());
                }
                count++;
            }
        }

        printDivider();
        System.out.printf("  Total records: %d%n", list.size());
    }
}
