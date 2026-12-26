package com.bankatm.model;

	


import java.math.BigDecimal;

public class Account {

    private long accountNumber;
    private String customerName;
    private BigDecimal balance;

    public Account(long accountNumber, String customerName,
                   BigDecimal balance) {

        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = balance;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}


