
package com.bankatm.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import com.bankatm.model.Transaction;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ATMService atm = new ATMService();

        int mainChoice;

        do {

            System.out.println("\n================================");
            System.out.println("       WELCOME TO BANK ATM");
            System.out.println("================================");
            System.out.println("1. Create New Account");
            System.out.println("2. Customer Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            mainChoice = sc.nextInt();
            sc.nextLine();

            switch (mainChoice) {

                case 1:

                    System.out.println("\n===== ACCOUNT REGISTRATION =====");

                    System.out.print("Enter Account Number: ");
                    long newAccountNumber = sc.nextLong();
                    sc.nextLine();

                    System.out.print("Enter Customer Name: ");
                    String customerName = sc.nextLine();

                    System.out.print("Create 4-digit PIN: ");
                    String newPin = sc.nextLine();

                    if (!newPin.matches("[0-9]{4}")) {
                        System.out.println(
                                "Invalid PIN! Please enter exactly 4 digits.");
                        break;
                    }

                    System.out.print("Enter Opening Balance: Rs. ");
                    BigDecimal openingBalance = sc.nextBigDecimal();

                    if (openingBalance.compareTo(BigDecimal.ZERO) < 0) {
                        System.out.println("Invalid opening balance!");
                        break;
                    }

                    boolean created = atm.createAccount(
                            newAccountNumber,
                            customerName,
                            newPin,
                            openingBalance
                    );

                    if (created) {
                        System.out.println(
                                "\nAccount created successfully!");
                        System.out.println(
                                "Your account number is: "
                                + newAccountNumber);
                    } else {
                        System.out.println(
                                "\nAccount creation failed!");
                        System.out.println(
                                "The account number may already exist.");
                    }

                    break;

                case 2:

                    System.out.println("\n========== CUSTOMER LOGIN ==========");

                    System.out.print("Enter Account Number: ");
                    long accountNumber = sc.nextLong();

                    System.out.print("Enter PIN: ");
                    String pin = sc.next();

                    boolean loginResult = atm.login(accountNumber, pin);

                    if (loginResult) {

                        System.out.println("\nLogin successful!");
                        System.out.println("Welcome to Bank ATM!");

                        int choice = 0;

                        do {

                            System.out.println("\n========== ATM MENU ==========");
                            System.out.println("1. Balance Enquiry");
                            System.out.println("2. Deposit");
                            System.out.println("3. Withdraw");
                            System.out.println("4. Transaction History");
                            System.out.println("5. Logout");
                            System.out.print("Enter your choice: ");

                            choice = sc.nextInt();

                            switch (choice) {

                                case 1:

                                    BigDecimal balance =
                                            atm.getBalance(accountNumber);

                                    if (balance != null) {
                                        System.out.println(
                                                "Current Balance: Rs. "
                                                + balance.toPlainString());
                                    } else {
                                        System.out.println(
                                                "Unable to retrieve balance.");
                                    }

                                    break;

                                case 2:

                                    System.out.print(
                                            "Enter deposit amount: Rs. ");
                                    BigDecimal depositAmount =
                                            sc.nextBigDecimal();

                                    if (atm.deposit(
                                            accountNumber, depositAmount)) {

                                        System.out.println(
                                                "Deposit successful!");
                                        System.out.println(
                                                "Updated Balance: Rs. "
                                                + atm.getBalance(accountNumber));

                                    } else {
                                        System.out.println("Deposit failed!");
                                    }

                                    break;

                                case 3:

                                    System.out.print(
                                            "Enter withdrawal amount: Rs. ");
                                    BigDecimal withdrawalAmount =
                                            sc.nextBigDecimal();

                                    if (atm.withdraw(
                                            accountNumber, withdrawalAmount)) {

                                        System.out.println(
                                                "Withdrawal successful!");
                                        System.out.println(
                                                "Remaining Balance: Rs. "
                                                + atm.getBalance(accountNumber));

                                    } else {
                                        System.out.println(
                                                "Withdrawal failed! "
                                                + "Check your balance.");
                                    }

                                    break;

                                case 4:

                                    List<Transaction> transactions =
                                            atm.getTransactionHistory(
                                                    accountNumber);

                                    System.out.println(
                                            "\n===== TRANSACTION HISTORY =====");

                                    if (transactions.isEmpty()) {

                                        System.out.println(
                                                "No transactions found.");

                                    } else {

                                        for (Transaction t : transactions) {

                                            System.out.println(
                                                    "Transaction ID: "
                                                    + t.getTransactionId());

                                            System.out.println(
                                                    "Type: "
                                                    + t.getTransactionType());

                                            System.out.println(
                                                    "Amount: Rs. "
                                                    + t.getAmount());

                                            System.out.println(
                                                    "Date: "
                                                    + t.getTransactionDate());

                                            System.out.println(
                                                    "-------------------------");
                                        }
                                    }

                                    break;

                                case 5:

                                    System.out.println(
                                            "You have logged out successfully.");
                                    break;

                                default:

                                    System.out.println(
                                            "Invalid choice!");
                            }

                        } while (choice != 5);

                    } else {

                        System.out.println(
                                "\nInvalid account number or PIN!");
                    }

                    break;

                case 3:

                    System.out.println(
                            "Thank you for using Bank ATM!");
                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (mainChoice != 3);

        sc.close();
    }
}
