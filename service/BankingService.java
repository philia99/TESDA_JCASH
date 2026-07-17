package com.jcash.service;

import com.jcash.model.User;


public interface BankingService {
    void showBalance(User user);
    void cashIn(User user);
    void transfer(User sender);
}
