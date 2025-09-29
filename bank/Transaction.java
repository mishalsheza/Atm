package bank;

import java.time.LocalDateTime;

public class Transaction {
    public final TransactionType type;
    public final String details;
    public final double amount;
    public final LocalDateTime time = LocalDateTime.now();

    public Transaction(TransactionType type, String details, double amount) {
        this.type = type; this.details = details; this.amount = amount;
    }

    @Override public String toString() {
        return time + " | " + type + " | " + details + " | ₹" + String.format("%.2f", amount);
    }
    
}
