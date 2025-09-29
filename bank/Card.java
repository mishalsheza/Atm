package bank;

public class Card {
    public final String cardNumber;
    private final String pinHash; // simple demo hash
    public final String customerName;
    private boolean blocked = false;
    private int pinFailures = 0;

    // Link to primary account (for simplicity). Could map to multiple accounts in
    // real systems.
    public final String primaryAccountNumber;

    public Card(String cardNumber, String rawPin, String customerName, String primaryAccountNumber) {
        this.cardNumber = cardNumber;
        this.pinHash = Integer.toString(rawPin.hashCode());
        this.customerName = customerName;
        this.primaryAccountNumber = primaryAccountNumber;
    }

    public void ensureNotBlocked() throws AuthenticationException {
        if (blocked)
            throw new AuthenticationException("Card blocked. Please contact bank.");
    }

    public void verifyPin(String rawPin) throws AuthenticationException {
        ensureNotBlocked();
        if (!Integer.toString(rawPin.hashCode()).equals(pinHash)) {
            pinFailures++;
            if (pinFailures >= 3) {
                blocked = true;
            }
            throw new AuthenticationException(blocked ? "Card blocked (3 invalid PIN tries)."
                    : "Invalid PIN.");
        }
        pinFailures = 0; // reset after success
    }
}
