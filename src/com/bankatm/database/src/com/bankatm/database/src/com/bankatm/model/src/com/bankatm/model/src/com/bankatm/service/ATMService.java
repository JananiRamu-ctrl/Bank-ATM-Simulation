
package com.bankatm.service;

import java.math.BigDecimal;
import java.util.List;

import com.bankatm.database.AccountDAO;
import com.bankatm.model.Account;
import com.bankatm.model.Transaction;

public class ATMService {

    private AccountDAO accountDAO = new AccountDAO();

    // Create account
    public boolean createAccount(long accountNumber,
                                 String customerName,
                                 String pin,
                                 BigDecimal balance) {

        try {
            String hashedPin = PinUtil.hashPin(pin);

            Account account = new Account(
                    accountNumber, customerName, balance);

            return accountDAO.createAccount(account, hashedPin);

        } catch (Exception e) {
            System.out.println("PIN processing failed.");
            e.printStackTrace();
            return false;
        }
    }

    // Login
    public boolean login(long accountNumber, String pin) {

        String storedHash = accountDAO.getPinHash(accountNumber);

        if (storedHash == null) {
            System.out.println("Account not found!");
            return false;
        }

        try {
            return PinUtil.verifyPin(pin, storedHash);

        } catch (Exception e) {
            System.out.println("PIN verification failed.");
            e.printStackTrace();
            return false;
        }
    }

    // Balance enquiry
    public BigDecimal getBalance(long accountNumber) {
        return accountDAO.getBalance(accountNumber);
    }

    // Deposit
    public boolean deposit(long accountNumber, BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Enter a valid deposit amount.");
            return false;
        }

        return accountDAO.deposit(accountNumber, amount);
    }

    // Withdrawal
    public boolean withdraw(long accountNumber, BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Enter a valid withdrawal amount.");
            return false;
        }

        return accountDAO.withdraw(accountNumber, amount);
    }

    // Transaction history
    public List<Transaction> getTransactionHistory(long accountNumber) {

        return accountDAO.getTransactionHistory(accountNumber);
    }
}
