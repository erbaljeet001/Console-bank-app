package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("Welcome to Console Bank");

        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();

        boolean running = true;

        while (running) {
            System.out.println("""
                    1) OPEN ACCOUNT
                    2) DEPOSIT
                    3) WITHDRAW
                    4) TRANSFER
                    5) ACCOUNT STATEMENT
                    6) LIST ACCOUNTS
                    7) SEARCH ACCOUNTS BY CUSTOMER NAME
                    0) EXIT
                    """);

            System.out.print("CHOOSE : ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> openAccount(scanner, bankService);
                case "2" -> deposit(scanner, bankService);
                case "3" -> withdraw(scanner, bankService);
                case "4" -> transfer(scanner, bankService);
                case "5" -> accountStatement(scanner, bankService);
                case "6" -> listAccounts(bankService);
                case "7" -> searchAccount(scanner, bankService);
                case "0" -> running = false;
                default -> System.out.println("Invalid choice!");
            }
        }

        scanner.close();
        System.out.println("Thank you for using Console Bank");
    }

    // ================= OPEN ACCOUNT =================
    private static void openAccount(Scanner scanner, BankService bankService) {
        try {
            System.out.print("Customer Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Customer Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Account Type (SAVINGS/CURRENT): ");
            String type = scanner.nextLine().trim();

            System.out.print("Initial Deposit (optional): ");
            String amountStr = scanner.nextLine().trim();

            Double initial = 0.0;

            if (!amountStr.isEmpty()) {
                try {
                    initial = Double.valueOf(amountStr);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid amount! Setting to 0");
                }
            }

            String accountNumber = bankService.openAccount(name, email, type);

            if (initial > 0) {
                bankService.deposit(accountNumber, initial, "INITIAL");
            }

            System.out.println(" Account opened: " + accountNumber);

        } catch (Exception e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }

    // ================= DEPOSIT =================
    private static void deposit(Scanner scanner, BankService bankService) {
        try {
            System.out.print("Account Number: ");
            String accountNumber = scanner.nextLine().trim();

            System.out.print("Amount: ");
            Double amount = Double.valueOf(scanner.nextLine().trim());

            bankService.deposit(accountNumber, amount, "DEPOSIT");

            System.out.println(" Deposit Successful");

        } catch (NumberFormatException e) {
            System.out.println(" Invalid amount format!");
        } catch (Exception e) {
            System.out.println(" " + e.getMessage());
        }
    }

    // ================= WITHDRAW =================
    private static void withdraw(Scanner scanner, BankService bankService) {
        try {
            System.out.print("Account Number: ");
            String accountNumber = scanner.nextLine().trim();

            System.out.print("Amount: ");
            Double amount = Double.valueOf(scanner.nextLine().trim());

            bankService.withdraw(accountNumber, amount, "WITHDRAW");

            System.out.println("✅ Withdraw Successful");

        } catch (NumberFormatException e) {
            System.out.println(" Invalid amount format!");
        } catch (Exception e) {
            System.out.println(" " + e.getMessage());
        }
    }

    // ================= TRANSFER =================
    private static void transfer(Scanner scanner, BankService bankService) {
        try {
            System.out.print("From Account: ");
            String fromAcc = scanner.nextLine().trim();

            System.out.print("To Account: ");
            String toAcc = scanner.nextLine().trim();

            System.out.print("Amount: ");
            Double amount = Double.valueOf(scanner.nextLine().trim());

            bankService.transfer(fromAcc, toAcc, amount, "TRANSFER");

            System.out.println(" Transfer Successful");

        } catch (NumberFormatException e) {
            System.out.println(" Invalid amount format!");
        } catch (Exception e) {
            System.out.println(" " + e.getMessage());
        }
    }

    // ================= STATEMENT =================
    private static void accountStatement(Scanner scanner, BankService bankService) {
        try {
            System.out.print("Account Number: ");
            String account = scanner.nextLine().trim();

            var list = bankService.getStatement(account);

            if (list.isEmpty()) {
                System.out.println("⚠ No transactions found!");
                return;
            }

            System.out.println("\n---- ACCOUNT STATEMENT ----");

            list.forEach(t ->
                    System.out.println(
                            t.getTimestamp() + " | " +
                                    t.getType() + " | " +
                                    t.getAmount() + " | " +
                                    t.getNote()
                    )
            );

        } catch (Exception e) {
            System.out.println(" " + e.getMessage());
        }
    }

    // ================= LIST =================
    private static void listAccounts(BankService bankService) {
        var list = bankService.listaccounts();

        if (list.isEmpty()) {
            System.out.println("No accounts found!");
            return;
        }

        System.out.println("\n---- ALL ACCOUNTS ----");

        list.forEach(a ->
                System.out.println(
                        a.getAccountNumber() + " | " +
                                a.getAccountType() + " | " +
                                a.getBalance()
                )
        );
    }

    // ================= SEARCH =================
    private static void searchAccount(Scanner scanner, BankService bankService) {
        try {
            System.out.print("Customer name contains: ");
            String q = scanner.nextLine().trim();

            var list = bankService.searchAccountByCustomerName(q);

            if (list.isEmpty()) {
                System.out.println("No matching accounts found!");
                return;
            }

            list.forEach(a ->
                    System.out.println(
                            a.getAccountNumber() + " | " +
                                    a.getAccountType() + " | " +
                                    a.getBalance()
                    )
            );

        } catch (Exception e) {
            System.out.println(" " + e.getMessage());
        }
    }
}