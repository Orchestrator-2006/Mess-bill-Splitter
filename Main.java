import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console entry point for the Mess Bill Splitter application.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        BillSplitter billSplitter = new BillSplitter();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readIntInput();

            switch (choice) {
                case 1:
                    handleAddMember(billSplitter);
                    break;
                case 2:
                    handleAddExpense(billSplitter);
                    break;
                case 3:
                    handleViewExpenses(billSplitter);
                    break;
                case 4:
                    handleCalculateBalances(billSplitter);
                    break;
                case 5:
                    handleShowSettlements(billSplitter);
                    break;
                case 6:
                    System.out.println("Thank you for using Mess Bill Splitter. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 6.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("======= MESS BILL SPLITTER =======");
        System.out.println("1. Add Member");
        System.out.println("2. Add Expense");
        System.out.println("3. View All Expenses");
        System.out.println("4. Calculate Balances");
        System.out.println("5. Show Settlement Summary");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");
    }

    private static int readIntInput() {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double readDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid numeric amount.");
            }
        }
    }

    private static void handleAddMember(BillSplitter billSplitter) {
        System.out.print("Enter member name: ");
        String name = scanner.nextLine();
        billSplitter.addMember(name);
    }

    private static void handleAddExpense(BillSplitter billSplitter) {
        if (billSplitter.getMembers().isEmpty()) {
            System.out.println("No members found. Please add members before recording expenses.");
            return;
        }

        System.out.print("Enter payer name: ");
        String payerName = scanner.nextLine();

        double amount = readDoubleInput("Enter expense amount (Rs.): ");

        System.out.print("Enter expense purpose/description: ");
        String description = scanner.nextLine();

        billSplitter.addExpense(payerName, amount, description);
    }

    private static void handleViewExpenses(BillSplitter billSplitter) {
        List<Expense> expenses = billSplitter.getExpenses();
        if (expenses.isEmpty()) {
            System.out.println("No expenses have been recorded yet.");
            return;
        }

        System.out.println("--- Recorded Expenses ---");
        for (int i = 0; i < expenses.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, expenses.get(i));
        }
        System.out.printf("Total Expenses: Rs. %.2f%n", billSplitter.getTotalExpenses());
    }

    private static void handleCalculateBalances(BillSplitter billSplitter) {
        List<String> members = billSplitter.getMembers();
        if (members.isEmpty()) {
            System.out.println("No members in the group. Add members first.");
            return;
        }

        if (billSplitter.getExpenses().isEmpty()) {
            System.out.println("No expenses recorded yet. Total expense is Rs. 0.00; all members are settled.");
            return;
        }

        double total = billSplitter.getTotalExpenses();
        double share = billSplitter.getEqualShare();
        Map<String, Double> balances = billSplitter.getBalances();

        System.out.println("--- Balance Summary ---");
        System.out.printf("Total Group Expenses : Rs. %.2f%n", total);
        System.out.printf("Equal Share/Member   : Rs. %.2f%n", share);
        System.out.println("Individual Balances:");

        for (String member : members) {
            double balance = balances.getOrDefault(member, 0.0);
            if (balance >= 0.01) {
                System.out.printf("  - %s receives Rs. %.2f%n", member, balance);
            } else if (balance <= -0.01) {
                System.out.printf("  - %s owes Rs. %.2f%n", member, Math.abs(balance));
            } else {
                System.out.printf("  - %s is settled.%n", member);
            }
        }
    }

    private static void handleShowSettlements(BillSplitter billSplitter) {
        List<String> members = billSplitter.getMembers();
        if (members.isEmpty()) {
            System.out.println("No members in the group. Add members first.");
            return;
        }

        if (billSplitter.getExpenses().isEmpty()) {
            System.out.println("No expenses recorded yet. No settlements needed.");
            return;
        }

        List<String> settlements = billSplitter.generateSettlements();
        System.out.println("--- Settlement Summary ---");
        if (settlements.isEmpty()) {
            System.out.println("All members are already settled!");
        } else {
            for (String settlement : settlements) {
                System.out.println("  * " + settlement);
            }
        }
    }
}
