package com.jcash.service;

import com.jcash.model.Transaction;
import com.jcash.model.User;
import com.jcash.util.InputUtil;

import java.sql.*;


public class AccountService extends BaseService implements BankingService {

    private final TransactionService transactionService = new TransactionService();
    private final AuthService        authService        = new AuthService();



    @Override
    public void showBalance(User user) {
        refreshBalance(user);
        printDivider();
        System.out.println("         Account Balance");
        printDivider();
        System.out.printf("  Name    : %s%n", user.getFullName());
        System.out.printf("  Mobile  : %s%n", user.getMaskedMobile());
        System.out.printf("  Balance : %s%n", user.getFormattedBalance());
        printDivider();
    }



    @Override
    public void cashIn(User user) {
        System.out.println("\n-- Cash In --");

        double amount = InputUtil.readAmount("  Enter amount to add: PHP ");

        System.out.printf("%n  Add PHP %,.2f to your account? (yes/no): ", amount);
        String confirm = InputUtil.readLine("");

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }

        double newBalance = user.getBalance() + amount;

        if (updateBalance(user.getId(), newBalance)) {
            user.setBalance(newBalance);

            Transaction tx = new Transaction(
                    user.getId(),
                    Transaction.CASH_IN,
                    amount,
                    "Cash in via JCash app"
            );
            transactionService.saveTransaction(tx);
            user.addTransaction(tx);

            System.out.println("\n  Cash in successful!");
            System.out.printf("  Added      : PHP %,.2f%n", amount);
            System.out.printf("  New Balance: %s%n", user.getFormattedBalance());
        } else {
            System.out.println("  Transaction failed. Please try again.");
        }
    }



    @Override
    public void transfer(User sender) {
        System.out.println("\n-- Send Money --");

        String receiverMobile = InputUtil.readLine("  Receiver's Mobile Number: ");

        if (receiverMobile.equals(sender.getMobile())) {
            System.out.println("  You cannot transfer to your own account.");
            return;
        }

        User receiver = authService.findUserByMobile(receiverMobile);

        if (receiver == null) {
            System.out.println("  Mobile number not found in JCash.");
            return;
        }

        System.out.println("  Sending to: " + receiver.getFullName()
                + " (" + receiver.getMaskedMobile() + ")");

        double amount = InputUtil.readAmount("  Amount to send: PHP ");

        refreshBalance(sender);
        if (amount > sender.getBalance()) {
            System.out.printf("  Insufficient balance. Available: %s%n",
                    sender.getFormattedBalance());
            return;
        }

        System.out.printf("%n  Send PHP %,.2f to %s? (yes/no): ",
                amount, receiver.getFullName());
        String confirm = InputUtil.readLine("");

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("  Cancelled.");
            return;
        }

        double senderNewBalance   = sender.getBalance()   - amount;
        double receiverNewBalance = receiver.getBalance() + amount;

        boolean senderOk   = updateBalance(sender.getId(),   senderNewBalance);
        boolean receiverOk = updateBalance(receiver.getId(), receiverNewBalance);

        if (senderOk && receiverOk) {
            sender.setBalance(senderNewBalance);

            Transaction txOut = new Transaction(
                    sender.getId(), Transaction.TRANSFER_OUT, amount,
                    "Sent to " + receiver.getFullName() + " (" + receiver.getMobile() + ")"
            );
            transactionService.saveTransaction(txOut);
            sender.addTransaction(txOut);

            Transaction txIn = new Transaction(
                    receiver.getId(), Transaction.TRANSFER_IN, amount,
                    "Received from " + sender.getFullName() + " (" + sender.getMobile() + ")"
            );
            transactionService.saveTransaction(txIn);

            System.out.println("\n  Transfer successful!");
            System.out.printf("  Sent           : PHP %,.2f%n", amount);
            System.out.printf("  To             : %s%n", receiver.getFullName());
            System.out.printf("  Remaining Bal. : %s%n", sender.getFormattedBalance());
        } else {
            System.out.println("  Transfer failed. Please contact support.");
        }
    }



    private boolean updateBalance(int userId, double newBalance) {
        String sql = "UPDATE users SET balance = ? WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setDouble(1, newBalance);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
            return false;
        }
    }

    private void refreshBalance(User user) {
        String sql = "SELECT balance FROM users WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, user.getId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) user.setBalance(rs.getDouble("balance"));
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
    }
}
