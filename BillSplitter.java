import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages group members, shared expenses, balance calculations,
 * and debt settlement logic for the Mess Bill Splitter.
 */
public class BillSplitter {
    private final ArrayList<String> members;
    private final ArrayList<Expense> expenses;
    private final HashMap<String, Double> balances;

    public BillSplitter() {
        this.members = new ArrayList<>();
        this.expenses = new ArrayList<>();
        this.balances = new HashMap<>();
    }

    /**
     * Rounds a monetary value to two decimal places.
     */
    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Finds the registered member name matching the input (case-insensitive),
     * or returns null if not found.
     */
    private String findRegisteredMember(String name) {
        if (name == null) {
            return null;
        }
        String trimmed = name.trim();
        for (String member : members) {
            if (member.equalsIgnoreCase(trimmed)) {
                return member;
            }
        }
        return null;
    }

    /**
     * Adds a new member to the group after validating non-empty and unique name.
     *
     * @param name Name of the member to add
     * @return true if added successfully, false otherwise
     */
    public boolean addMember(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Error: Member name cannot be empty.");
            return false;
        }

        String trimmedName = name.trim();
        if (findRegisteredMember(trimmedName) != null) {
            System.out.println("Error: Member '" + trimmedName + "' already exists in the group.");
            return false;
        }

        members.add(trimmedName);
        balances.put(trimmedName, 0.0);
        System.out.println("Member '" + trimmedName + "' added successfully.");
        return true;
    }

    /**
     * Records a new expense paid by a registered member.
     *
     * @param payerName   Name of the member who paid
     * @param amount      Expense amount (must be > 0)
     * @param description Purpose of the expense
     * @return true if recorded successfully, false otherwise
     */
    public boolean addExpense(String payerName, double amount, String description) {
        if (members.isEmpty()) {
            System.out.println("Error: No members in the group. Please add members first.");
            return false;
        }

        String registeredPayer = findRegisteredMember(payerName);
        if (registeredPayer == null) {
            System.out.println("Error: '" + (payerName == null ? "" : payerName.trim())
                    + "' is not a registered member.");
            return false;
        }

        if (amount <= 0) {
            System.out.println("Error: Expense amount must be greater than zero.");
            return false;
        }

        String cleanDescription = (description == null || description.trim().isEmpty())
                ? "General Mess Expense"
                : description.trim();

        Expense expense = new Expense(registeredPayer, amount, cleanDescription);
        expenses.add(expense);
        calculateBalances();
        System.out.println("Expense recorded: " + expense);
        return true;
    }

    /**
     * Returns an unmodifiable copy of the recorded expenses.
     */
    public List<Expense> getExpenses() {
        return new ArrayList<>(expenses);
    }

    /**
     * Returns a copy of the registered members list.
     */
    public List<String> getMembers() {
        return new ArrayList<>(members);
    }

    /**
     * Calculates the total group expenses.
     */
    public double getTotalExpenses() {
        double total = 0.0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return roundToTwoDecimals(total);
    }

    /**
     * Calculates the equal share per member.
     */
    public double getEqualShare() {
        if (members.isEmpty()) {
            return 0.0;
        }
        return roundToTwoDecimals(getTotalExpenses() / members.size());
    }

    /**
     * Calculates and updates each member's net balance in the HashMap.
     * Positive balance = member should receive money.
     * Negative balance = member owes money.
     */
    public void calculateBalances() {
        balances.clear();
        if (members.isEmpty()) {
            return;
        }

        // Track total amount paid by each member
        HashMap<String, Double> totalPaid = new HashMap<>();
        for (String member : members) {
            totalPaid.put(member, 0.0);
        }

        for (Expense expense : expenses) {
            String payer = expense.getPayerName();
            totalPaid.put(payer, totalPaid.get(payer) + expense.getAmount());
        }

        double equalShare = getTotalExpenses() / members.size();

        for (String member : members) {
            double netBalance = roundToTwoDecimals(totalPaid.get(member) - equalShare);
            if (Math.abs(netBalance) < 0.01) {
                netBalance = 0.0;
            }
            balances.put(member, netBalance);
        }
    }

    /**
     * Returns a copy of the current member balances map.
     */
    public Map<String, Double> getBalances() {
        calculateBalances();
        return new HashMap<>(balances);
    }

    /**
     * Generates a list of settlement instructions showing who should pay whom.
     * Uses a greedy matching approach between debtors and creditors.
     *
     * @return List of formatted settlement strings
     */
    public List<String> generateSettlements() {
        calculateBalances();
        List<String> settlements = new ArrayList<>();

        if (members.isEmpty() || expenses.isEmpty()) {
            return settlements;
        }

        // Separate members into creditors (positive balance) and debtors (negative balance)
        List<Map.Entry<String, Double>> creditors = new ArrayList<>();
        List<Map.Entry<String, Double>> debtors = new ArrayList<>();

        for (String member : members) {
            double balance = balances.getOrDefault(member, 0.0);
            if (balance >= 0.01) {
                creditors.add(Map.entry(member, balance));
            } else if (balance <= -0.01) {
                debtors.add(Map.entry(member, Math.abs(balance)));
            }
        }

        // Sort descending by amount for clean, deterministic settlements
        creditors.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        debtors.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        double[] creditorRemaining = new double[creditors.size()];
        for (int i = 0; i < creditors.size(); i++) {
            creditorRemaining[i] = creditors.get(i).getValue();
        }

        double[] debtorRemaining = new double[debtors.size()];
        for (int i = 0; i < debtors.size(); i++) {
            debtorRemaining[i] = debtors.get(i).getValue();
        }

        int i = 0; // debtor index
        int j = 0; // creditor index

        while (i < debtors.size() && j < creditors.size()) {
            double owe = debtorRemaining[i];
            double receive = creditorRemaining[j];
            double transfer = roundToTwoDecimals(Math.min(owe, receive));

            if (transfer >= 0.01) {
                String debtorName = debtors.get(i).getKey();
                String creditorName = creditors.get(j).getKey();
                settlements.add(String.format("%s pays Rs. %.2f to %s", debtorName, transfer, creditorName));
            }

            debtorRemaining[i] = roundToTwoDecimals(owe - transfer);
            creditorRemaining[j] = roundToTwoDecimals(receive - transfer);

            if (debtorRemaining[i] < 0.01) {
                i++;
            }
            if (creditorRemaining[j] < 0.01) {
                j++;
            }
        }

        return settlements;
    }
}
