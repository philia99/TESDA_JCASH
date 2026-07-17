package com.jcash.service;

import com.jcash.model.User;
import com.jcash.util.InputUtil;

import java.sql.*;
import java.time.LocalDateTime;


public class AuthService extends BaseService {

    private static final int MAX_ATTEMPTS = 3;


    public User login() {
        System.out.println("\n-- LOGIN --");

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.println("\n  Attempt " + attempt + " of " + MAX_ATTEMPTS);

            String mobile = InputUtil.readLine("  Mobile Number : ");
            String pin    = InputUtil.readPin ("  PIN           : ");

            User user = findUser(mobile, pin);

            if (user != null) {
                System.out.println("\n  Login successful. Welcome, " + user.getFullName() + "!");
                return user;
            }

            int remaining = MAX_ATTEMPTS - attempt;
            if (remaining > 0) {
                System.out.println("  Incorrect mobile or PIN. " + remaining + " attempt(s) left.");
            } else {
                System.out.println("  Too many failed attempts. Account temporarily locked.");
            }
        }

        return null;
    }


    public boolean register() {
        System.out.println("\n-- REGISTER --");

        String fullName = InputUtil.readLine("  Full Name      : ");
        if (fullName.isEmpty()) {
            System.out.println("  Full name cannot be empty.");
            return false;
        }

        String mobile = InputUtil.readLine("  Mobile Number  : ");
        if (mobile.length() != 11 || !mobile.startsWith("09")) {
            System.out.println("  Invalid mobile number. Must be 11 digits starting with 09.");
            return false;
        }

        // Check if mobile already exists
        if (findUserByMobile(mobile) != null) {
            System.out.println("  Mobile number already registered.");
            return false;
        }

        String pin     = InputUtil.readPin("  Set PIN (6 digits) : ");
        String pinConf = InputUtil.readPin("  Confirm PIN        : ");

        if (!pin.equals(pinConf)) {
            System.out.println("  PINs do not match.");
            return false;
        }

        if (pin.length() != 6 || !pin.matches("\\d+")) {
            System.out.println("  PIN must be exactly 6 digits.");
            return false;
        }


        String sql = "INSERT INTO users (mobile, pin, full_name, balance) VALUES (?, ?, ?, 0.00)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, mobile);
            stmt.setString(2, pin);
            stmt.setString(3, fullName);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("\n  Account created successfully!");
                System.out.println("  Welcome to JCash, " + fullName + "!");
                System.out.println("  You can now log in with your mobile and PIN.");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }

        return false;
    }



    private User findUser(String mobile, String pin) {
        String sql = "SELECT * FROM users WHERE mobile = ? AND pin = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, mobile);
            stmt.setString(2, pin);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        return null;
    }

    public User findUserByMobile(String mobile) {
        String sql = "SELECT * FROM users WHERE mobile = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, mobile);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.out.println("  [DB ERROR] " + e.getMessage());
        }
        return null;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("mobile"),
                rs.getString("pin"),
                rs.getString("full_name"),
                rs.getDouble("balance"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
