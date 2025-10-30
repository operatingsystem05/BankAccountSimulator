package org.example.app;

import org.example.dao.AccountDAO;
import org.example.service.BankService;
import org.example.model.Account;
import java.util.Scanner;

public class App
{
    public static void main(String[] args)
    {
        Scanner sc = new Scanner(System.in);
        AccountDAO accountDAO = new AccountDAO();
        BankService service = new BankService();
        Account currentUser = null;

        while (currentUser == null)
        {
            System.out.println("\n===== Bank Account Simulator =====");
            System.out.print("Enter name of account holder: ");
            String name = sc.nextLine();
            System.out.print("Enter password of account: ");
            String password = sc.nextLine();
            currentUser = accountDAO.login(name, password);
        }

        while (true)
        {
            System.out.println("\n===== Bank Account Operations =====");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice)
            {
                case 1:
                    System.out.print("Enter amount to deposit: ");
                    double depositAmount = sc.nextInt();
                    service.deposit(currentUser, depositAmount);
                    break;

                case 2:
                    System.out.print("Enter amount to withdraw: ");
                    int withdrawAmount = sc.nextInt();
                    service.withdraw(currentUser, withdrawAmount);
                    break;

                case 3:
                    System.out.print("Enter recipient's name: ");
                    String toAccountName = sc.nextLine();
                    System.out.print("Enter amount to transfer: ");
                    double transferAmount = sc.nextDouble();
                    sc.nextLine();
                    service.transfer(currentUser, toAccountName, transferAmount);
                    break;

                case 4:
                    System.out.println("Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
    }
}
