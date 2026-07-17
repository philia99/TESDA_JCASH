package com.jcash.service;

import com.jcash.util.DBConnection;

import java.sql.Connection;


public abstract class BaseService {


    protected Connection getConnection() {
        return DBConnection.getConnection();
    }


    protected void printDivider() {
        System.out.println("  ----------------------------------------");
    }
}
