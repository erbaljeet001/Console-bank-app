package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;
import exceptions.ValidationException;
import repository.Accountrepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import util.Validation;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    private final Accountrepository accountrepository = new Accountrepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    // ================= VALIDATIONS =================

    private final Validation<String> validateName = name -> {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name is required!");
        }
    };

    private final Validation<String> validateEmail = email -> {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new ValidationException("Invalid email!");
        }
    };

    private final Validation<String> validateType = type -> {
        if (type == null ||
                (!type.equalsIgnoreCase("SAVINGS") && !type.equalsIgnoreCase("CURRENT"))) {
            throw new ValidationException("Type must be SAVINGS or CURRENT");
        }
    };

    private final Validation<Double> validateAmountPositive = amount -> {
        if (amount == null || amount <= 0) {
            throw new ValidationException("Amount must be greater than 0");
        }
    };

    private Account validateAccountExists(String accountNumber) {
        return accountrepository.findByNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found: " + accountNumber));
    }

    private void validateSufficientBalance(Account account, Double amount) {
        if (account.getBalance() < amount) {
            throw new InsufficientFundsException("Insufficient balance!");
        }
    }

    // ================= METHODS =================

    @Override
    public String openAccount(String name, String email, String accountType) {

        validateName.validate(name);
        validateEmail.validate(email);
        validateType.validate(accountType);

        accountType = accountType.toUpperCase();

        String customerId = UUID.randomUUID().toString();

        Customer c = new Customer(customerId, name, email);
        customerRepository.save(c);

        String accountNumber = getAccountNumber();

        Account account = new Account(accountNumber, accountType, 0.0, customerId);
        accountrepository.save(account);

        return accountNumber;
    }

    @Override
    public List<Account> listaccounts() {
        return accountrepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String depositType) {

        validateAmountPositive.validate(amount);

        Account account = validateAccountExists(accountNumber);

        account.setBalance(account.getBalance() + amount);

        transactionRepository.add(new Transaction(
                UUID.randomUUID().toString(),
                Type.DEPOSIT,
                account.getAccountNumber(),
                amount,
                LocalDateTime.now(),
                depositType
        ));
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {

        validateAmountPositive.validate(amount);

        Account account = validateAccountExists(accountNumber);

        validateSufficientBalance(account, amount);

        account.setBalance(account.getBalance() - amount);

        transactionRepository.add(new Transaction(
                UUID.randomUUID().toString(),
                Type.WITHDRAW,
                account.getAccountNumber(),
                amount,
                LocalDateTime.now(),
                note
        ));
    }

    @Override
    public void transfer(String fromAcc, String toAcc, Double amount, String note) {

        if (fromAcc.equals(toAcc)) {
            throw new ValidationException("Cannot transfer to same account!");
        }

        validateAmountPositive.validate(amount);

        Account fromAccount = validateAccountExists(fromAcc);
        Account toAccount = validateAccountExists(toAcc);

        validateSufficientBalance(fromAccount, amount);

        // balance update
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);

        transactionRepository.add(new Transaction(
                UUID.randomUUID().toString(),
                Type.TRANSFER_OUT,
                fromAcc,
                amount,
                LocalDateTime.now(),
                "Transfer to " + toAcc
        ));

        transactionRepository.add(new Transaction(
                UUID.randomUUID().toString(),
                Type.TRANSFER_IN,
                toAcc,
                amount,
                LocalDateTime.now(),
                "Transfer from " + fromAcc
        ));
    }

    @Override
    public List<Transaction> getStatement(String account) {

        validateAccountExists(account);

        return transactionRepository.findByAccount(account).stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountByCustomerName(String q) {

        String query = (q == null) ? "" : q.toLowerCase();

        return customerRepository.findAll().stream()
                .filter(c -> c.getName().toLowerCase().contains(query))
                .flatMap(c -> accountrepository.findByCustomerId(c.getId()).stream())
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    // ================= HELPER =================

    private String getAccountNumber() {
        int size = accountrepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }
}