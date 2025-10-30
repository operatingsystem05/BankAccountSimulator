package org.example.service;

import org.example.dao.AccountDAO;
import org.example.model.Account;


import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class BankService
{
    AccountDAO dao = new AccountDAO();

    public void deposit(Account account, double amount) { dao.deposit(account, amount); }
    public void withdraw(Account account, double amount) { dao.withdraw(account, amount); }
    public void transfer(Account fromAccount, String toAccountName, double amount) { dao.transfer(fromAccount, toAccountName, amount);}
}