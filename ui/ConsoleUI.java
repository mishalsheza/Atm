package ui;

import bank.*;
import core.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    public static void runDemo() throws Exception {
        // --- Setup bank data ---
        Bank bank = new Bank();
        CheckingAccount a1 = new CheckingAccount("CHK001", 50000);
        SavingsAccount  a2 = new SavingsAccount ("SAV002", 150000);
        bank.addAccount(a1); bank.addAccount(a2);

        Card c1 = new Card("4111111111111111", "1234", "Sheza Mishal", "CHK001");
        bank.addCard(c1);

        // --- Setup ATM with cash ---
        Map<Integer,Integer> cash = new HashMap<>();
        cash.put(2000, 10);
        cash.put(500,  20);
        cash.put(200,  30);
        cash.put(100,  50);
        CashDispenser dispenser = new CashDispenser(cash);

        ATM atm = new ATM("ATM-IND-0001", bank, dispenser);
        atm.printCashInventory();

        // --- Simple console loop ---
        Scanner sc = new Scanner(System.in);
        try {
            System.out.print("Insert card number: ");
            String cardNo = sc.nextLine().trim();
            atm.insertCard(cardNo);

            System.out.print("Enter PIN: ");
            String pin = sc.nextLine().trim();
            atm.enterPin(pin);

            boolean running = true;
            while(running){
                System.out.println("\nChoose: 1)Balance 2)Deposit 3)Withdraw 4)Transfer 5)MiniStmt 6)CashInv 7)Exit");
                String choice = sc.nextLine().trim();
                try{
                    switch (choice){
                        case "1":
                            System.out.println("Balance: ₹" + atm.balance());
                            break;
                        case "2":
                            System.out.print("Deposit amount: ");
                            double dep = Double.parseDouble(sc.nextLine());
                            atm.deposit(dep);
                            System.out.println("Deposited.");
                            break;
                        case "3":
                            System.out.print("Withdraw amount: ");
                            int w = Integer.parseInt(sc.nextLine());
                            var notes = atm.withdraw(w);
                            System.out.println("Dispensed: " + notes);
                            break;
                        case "4":
                            System.out.print("To Account: ");
                            String to = sc.nextLine().trim();
                            System.out.print("Amount: ");
                            double amt = Double.parseDouble(sc.nextLine());
                            atm.transfer(to, amt);
                            System.out.println("Transferred.");
                            break;
                        case "5":
                            System.out.println("Mini Statement (last 10):");
                            for(Transaction t: atm.miniStatement()) System.out.println(t);
                            break;
                        case "6":
                            atm.printCashInventory();
                            break;
                        case "7":
                            running = false;
                            break;
                        default:
                            System.out.println("Invalid option.");
                    }
                } catch (AuthenticationException | InsufficientFundsException ex){
                    System.out.println("Error: " + ex.getMessage());
                } catch (Exception ex){
                    System.out.println("Unexpected: " + ex.getMessage());
                }
            }
        } finally {
            // eject
            atm.ejectCard();
            System.out.println("Card ejected. Goodbye.");
        }
    }
}
