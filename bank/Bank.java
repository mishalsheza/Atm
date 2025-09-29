package bank;

import java.time.LocalDate;
import java.util.*;

public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();
    private final Map<String, Card> cards = new HashMap<>();
    private final Map<String, Double> withdrawnToday = new HashMap<>();
    private final double DAILY_LIMIT = 20000.0; // ₹ per card per day

    public void addAccount(Account a) {
        accounts.put(a.getAccountNumber(), a);
    }

    public void addCard(Card c) {
        cards.put(c.cardNumber, c);
    }

    public Card getCard(String cardNumber) {
        return cards.get(cardNumber);
    }

    public Account getAccount(String acc) {
        return accounts.get(acc);
    }

    public void authenticate(String cardNumber, String pin) throws AuthenticationException {
        Card c = cards.get(cardNumber);
        if (c == null)
            throw new AuthenticationException("Unknown card");
        c.verifyPin(pin);
    }

    public void recordWithdrawal(String cardNumber, double amount) throws InsufficientFundsException {
        String key = cardNumber + "|" + LocalDate.now();
        double used = withdrawnToday.getOrDefault(key, 0.0);
        if (used + amount > DAILY_LIMIT)
            throw new InsufficientFundsException("Daily limit exceeded. Limit ₹" + DAILY_LIMIT);
        withdrawnToday.put(key, used + amount);
    }

    public void transfer(String fromAcc, String toAcc, double amount) throws InsufficientFundsException {
        Account from = accounts.get(fromAcc);
        Account to = accounts.get(toAcc);
        if (from == null || to == null)
            throw new IllegalArgumentException("Account not found");
        from.debit(amount, "Transfer to " + toAcc);
        to.credit(amount, "Transfer from " + fromAcc);
        from.addTxn(new Transaction(TransactionType.TRANSFER, "To " + toAcc, amount));
        to.addTxn(new Transaction(TransactionType.TRANSFER, "From " + fromAcc, amount));
    }
}
