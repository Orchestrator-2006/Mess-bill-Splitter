/**
 * Represents a single shared expense in the mess or hostel group.
 */
public class Expense {
    private final String payerName;
    private final double amount;
    private final String description;

    /**
     * Constructs an Expense with the payer's name, amount, and purpose/description.
     *
     * @param payerName   Name of the member who paid
     * @param amount      Expense amount in Rs.
     * @param description Purpose or description of the expense
     */
    public Expense(String payerName, double amount, String description) {
        this.payerName = payerName;
        this.amount = Math.round(amount * 100.0) / 100.0;
        this.description = description;
    }

    public String getPayerName() {
        return payerName;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("%s paid Rs. %.2f for %s", payerName, amount, description);
    }
}
