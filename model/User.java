package com.jcash.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class User {

    private int               id;
    private String            mobile;
    private String            pin;
    private String            fullName;
    private double            balance;
    private LocalDateTime     createdAt;
    private List<Transaction> transactions;


    public User(int id, String mobile, String pin, String fullName,
                double balance, LocalDateTime createdAt) {
        this.id           = id;
        this.mobile       = mobile;
        this.pin          = pin;
        this.fullName     = fullName;
        this.balance      = balance;
        this.createdAt    = createdAt;
        this.transactions = new ArrayList<>();
    }



    public int getId()                         { return id; }
    public String getMobile()                  { return mobile; }
    public String getPin()                     { return pin; }
    public String getFullName()                { return fullName; }
    public double getBalance()                 { return balance; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public List<Transaction> getTransactions() { return transactions; }



    public void setId(int id)                           { this.id = id; }
    public void setMobile(String mobile)                { this.mobile = mobile; }
    public void setPin(String pin)                      { this.pin = pin; }
    public void setFullName(String fullName)            { this.fullName = fullName; }
    public void setBalance(double balance)              { this.balance = balance; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }



    public void addTransaction(Transaction t) {
        this.transactions.add(t);
    }


    public String getMaskedMobile() {
        if (mobile == null || mobile.length() < 4) return mobile;
        return mobile.substring(0, 4) + "*****" + mobile.substring(mobile.length() - 2);
    }

    public String getFormattedBalance() {
        return String.format("PHP %,.2f", balance);
    }
}