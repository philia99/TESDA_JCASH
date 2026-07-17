package com.jcash.model;

import java.time.LocalDateTime;

public class Transaction {

    public static final String CASH_IN       = "CASH_IN";
    public static final String TRANSFER_OUT  = "TRANSFER_OUT";
    public static final String TRANSFER_IN   = "TRANSFER_IN";

    private int           id;
    private int           userId;
    private String        type;
    private double        amount;
    private String        details;
    private LocalDateTime transactionDate;

    public Transaction(int userId, String type, double amount, String details) {
        this.userId          = userId;
        this.type            = type;
        this.amount          = amount;
        this.details         = details;
        this.transactionDate = LocalDateTime.now();
    }

    public Transaction(int id, int userId, String type, double amount,
                       String details, LocalDateTime transactionDate) {
        this.id              = id;
        this.userId          = userId;
        this.type            = type;
        this.amount          = amount;
        this.details         = details;
        this.transactionDate = transactionDate;
    }


    public int getId()                    { return id; }
    public int getUserId()                { return userId; }
    public String getType()               { return type; }
    public double getAmount()             { return amount; }
    public String getDetails()            { return details; }
    public LocalDateTime getTransactionDate() { return transactionDate; }



    public void setId(int id)             { this.id = id; }
    public void setUserId(int userId)     { this.userId = userId; }
    public void setType(String type)      { this.type = type; }
    public void setAmount(double amount)  { this.amount = amount; }
    public void setDetails(String details){ this.details = details; }
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }



    public String getTypeLabel() {
        if (type.equals(CASH_IN)) {
            return "[+] Cash In";
        } else if (type.equals(TRANSFER_OUT)) {
            return "[-] Transfer Out";
        } else if (type.equals(TRANSFER_IN)) {
            return "[+] Transfer In";
        } else {
            return type;
        }
    }
}