package core;

import bank.*;

import java.util.Map;

public class ATM {
    private final String atmId;
    private final Bank bank;
    private final CashDispenser dispenser;
    private final ReceiptPrinter printer = new ReceiptPrinter();
    private ATMState state = ATMState.IDLE;

    // session
    private Card currentCard;
    private Account currentAccount;

    public ATM(String atmId, Bank bank, CashDispenser dispenser){
        this.atmId = atmId; this.bank = bank; this.dispenser = dispenser;
    }

    public ATMState getState(){ return state; }

    public void insertCard(String cardNumber){
        if(state != ATMState.IDLE) throw new IllegalStateException("ATM busy");
        currentCard = bank.getCard(cardNumber);
        if(currentCard == null) throw new IllegalArgumentException("Unknown card");
        state = ATMState.AUTHENTICATED; // move to awaiting PIN step externally
    }

    public void enterPin(String pin) throws AuthenticationException {
        if(state != ATMState.AUTHENTICATED) throw new IllegalStateException("No card / wrong state");
        bank.authenticate(currentCard.cardNumber, pin);
        currentAccount = bank.getAccount(currentCard.primaryAccountNumber);
        state = ATMState.TRANSACTION_SELECTION;
    }

    public double balance(){
        ensureTransactionState();
        double bal = currentAccount.getBalance();
        currentAccount.addTxn(new Transaction(TransactionType.BALANCE, "Balance inquiry", 0));
        return bal;
    }

    public void deposit(double amount){
        ensureTransactionState();
        if(amount <= 0) throw new IllegalArgumentException("Invalid amount");
        currentAccount.credit(amount, "Cash deposit");
    }

    public Map<Integer,Integer> withdraw(int amount) throws Exception {
        ensureTransactionState();
        if(amount <= 0) throw new IllegalArgumentException("Invalid amount");
        if(amount % 100 != 0) throw new IllegalArgumentException("Amount must be multiple of 100");

        // daily limit & funds
        bank.recordWithdrawal(currentCard.cardNumber, amount);
        currentAccount.debit(amount, "ATM cash withdrawal");

        // cash availability
        Map<Integer,Integer> bundle = dispenser.dispense(amount);
        if(bundle == null){
            // rollback if dispenser cannot make exact amount
            currentAccount.credit(amount, "Rollback withdrawal - dispenser unable");
            throw new InsufficientFundsException("ATM cannot dispense requested combination.");
        }

        // receipt
        printer.printHeader(atmId);
        printer.printLine("Withdrawal: ₹" + amount);
        printer.printLine("Notes:");
        for(var e: bundle.entrySet()){
            if(e.getValue() > 0) printer.printLine("  ₹" + e.getKey() + " x " + e.getValue());
        }
        printer.printLine("Remaining balance: ₹" + String.format("%.2f", currentAccount.getBalance()));
        printer.printFooter();

        return bundle;
    }

    public void transfer(String toAccountNumber, double amount) throws Exception {
        ensureTransactionState();
        if(amount <= 0) throw new IllegalArgumentException("Invalid amount");
        bank.transfer(currentAccount.getAccountNumber(), toAccountNumber, amount);
    }

    public Iterable<Transaction> miniStatement(){
        ensureTransactionState();
        return currentAccount.getMiniStatement();
    }

    public void ejectCard(){
        currentCard = null;
        currentAccount = null;
        state = ATMState.IDLE;
    }

    private void ensureTransactionState(){
        if(state != ATMState.TRANSACTION_SELECTION) throw new IllegalStateException("Not authenticated");
    }

    // Diagnostics
    public void printCashInventory(){
        System.out.println("--- ATM Cash Inventory ---");
        System.out.println(dispenser.getInventory());
        System.out.println("Total: ₹" + dispenser.totalCash());
        System.out.println("--------------------------");
    }
}
