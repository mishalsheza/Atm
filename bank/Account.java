package bank;

import java.util.ArrayDeque;
import java.util.Deque;

public abstract class Account {
    protected final String accountNumber;
    protected double balance;
    private final Deque<Transaction> miniStatement = new ArrayDeque<>();
    private final int MAX_TXNS = 10;

    public Account(String accountNumber, double openingBalance){
        this.accountNumber = accountNumber;
        this.balance = openingBalance;
    }

    public String getAccountNumber(){ return accountNumber; }
    public double getBalance(){ return balance; }

    public void credit(double amount, String note){
        this.balance += amount;
        addTxn(new Transaction(TransactionType.DEPOSIT, note, amount));
    }

    public void debit(double amount, String note) throws InsufficientFundsException {
        if(balance < amount) throw new InsufficientFundsException("Insufficient balance");
        this.balance -= amount;
        addTxn(new Transaction(TransactionType.WITHDRAW, note, amount));
    }

    public void addTxn(Transaction t){
        miniStatement.addFirst(t);
        while(miniStatement.size() > MAX_TXNS) miniStatement.removeLast();
    }

    public Iterable<Transaction> getMiniStatement(){ return miniStatement; }
}
