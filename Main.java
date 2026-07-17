package com.jcash;

import com.jcash.model.User;
import com.jcash.service.AccountService;
import com.jcash.service.AuthService;
import com.jcash.service.TransactionService;
import com.jcash.util.DBConnection;
import com.jcash.util.InputUtil;

public class Main {

    public static void main(String[] args) {

        AuthService        authService        = new AuthService();
        AccountService     accountService     = new AccountService();
        TransactionService transactionService = new TransactionService();


        boolean appRunning = true;

        while (appRunning) {
            printStartMenu();
            int startChoice = InputUtil.readInt("  Choose: ");

            switch (startChoice) {

                case 1 -> {

                    User currentUser = authService.login();

                    if (currentUser == null) {
                        System.out.println("\n  Session ended. Please try again.");
                        break;
                    }

                    boolean loggedIn = true;

                    while (loggedIn) {
                        printMainMenu(currentUser.getFullName());
                        int choice = InputUtil.readInt("  Choose: ");

                        switch (choice) {
                            case 1 -> accountService.showBalance(currentUser);
                            case 2 -> accountService.cashIn(currentUser);
                            case 3 -> accountService.transfer(currentUser);
                            case 4 -> transactionService.showTransactionLogs(
                                    currentUser.getId(), currentUser.getFullName());
                            case 5 -> {
                                System.out.println("\n  Logged out successfully.");
                                System.out.println("  Thank you, " + currentUser.getFullName().split(" ")[0] + "!");
                                loggedIn = false;
                            }
                            default -> System.out.println("  Invalid option. Please choose 1-5.");
                        }
                    }
                }

                case 2 -> authService.register();

                case 3 -> {
                    System.out.println("\n  Thank you for using JCash Bank of the Philippines.");
                    System.out.println("  Goodbye!");
                    appRunning = false;
                }

                default -> System.out.println("  Invalid option. Please choose 1-3.");
            }
        }


        DBConnection.closeConnection();
        InputUtil.close();
    }

    private static void printStartMenu() {
        System.out.println("\n*======================================*");
        System.out.println("|    JCash Bank of the Philippines     |");
        System.out.println("*======================================*");
        System.out.println("|   1.  Login                          |");
        System.out.println("|   2.  Register                       |");
        System.out.println("|   3.  Exit                           |");
        System.out.println("*======================================*");
    }

    private static void printMainMenu(String name) {
        System.out.println("\n*======================================*");
        System.out.printf ("|  Hello, %-30s|%n", name + "!");
        System.out.println("*======================================*");
        System.out.println("|   1.  Check Balance                  |");
        System.out.println("|   2.  Cash In                        |");
        System.out.println("|   3.  Send Money                     |");
        System.out.println("|   4.  Transaction History            |");
        System.out.println("|   5.  Log Out                        |");
        System.out.println("*======================================*");
    }
}