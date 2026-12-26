# Mess Bill Splitter (Task 4)

A console-based Core Java application developed for **Task 4** of the **Ascent Labs Java Programming Internship**. It tracks shared hostel or mess expenses among group members, computes individual net balances, and generates a clear settlement summary showing who owes money to whom.

---

## Objectives

- Build an interactive, menu-driven console application using Core Java.
- Track shared group expenses with payer, amount, and purpose details.
- Calculate total group expenses, equal per-member shares, and individual net balances accurate to two decimal places.
- Automatically determine an optimal set of settlements between members who owe money (debtors) and members who should receive money (creditors).
- Handle invalid inputs and edge cases gracefully without crashing.

---

## Features

- **Add Members**: Register group members with validation against empty or duplicate names (case-insensitive).
- **Record Expenses**: Log expenses with payer name, amount (`> 0`), and purpose/description, verifying that the payer is a registered member.
- **View All Expenses**: Display a numbered list of all recorded expenses along with the total group spend.
- **Calculate Balances**: Compute total expenses, equal share per member, and each member's net balance (receives, owes, or settled).
- **Show Settlement Summary**: Generate step-by-step payment instructions (`Debtor pays Rs. X.XX to Creditor`) supporting multiple debtors and creditors.
- **Input Validation**: Gracefully handles invalid menu choices, non-numeric inputs, negative/zero amounts, empty/duplicate member names, unregistered payers, and empty group/expense states.

---

## Java Concepts Demonstrated

- **Object-Oriented Programming (OOP)**: Encapsulation with private fields, constructors, getters, and `toString()` override in `Expense.java`, plus separation of concerns between `Expense`, `BillSplitter`, and `Main`.
- **Java Collections Framework**:
  - `ArrayList<Expense>` to store and iterate over recorded expenses in order.
  - `ArrayList<String>` to maintain registered group members.
  - `HashMap<String, Double>` to map each member's name to their net balance.
- **Exception Handling**: `try-catch` blocks (`NumberFormatException`) for safe numeric parsing from `Scanner`.
- **String Formatting & Precision**: `String.format` / `System.out.printf` and two-decimal rounding (`Math.round(val * 100.0) / 100.0`) for accurate currency display.

---

## Project Structure

```text
Task 4/
├── Expense.java       # Model class representing a single expense
├── BillSplitter.java  # Business logic for members, expenses, balances, and settlements
├── Main.java          # Interactive console menu and user input handling
└── README.md          # Project documentation
```

---

## Compilation and Execution

Open a terminal inside the `Task 4` directory and run:

```bash
javac *.java
java Main
```

---

## Sample Input and Output

```text
======= MESS BILL SPLITTER =======
1. Add Member
2. Add Expense
3. View All Expenses
4. Calculate Balances
5. Show Settlement Summary
6. Exit
Enter your choice: 1
Enter member name: Amarnath
Member 'Amarnath' added successfully.

Enter your choice: 1
Enter member name: Rahul
Member 'Rahul' added successfully.

Enter your choice: 1
Enter member name: Priya
Member 'Priya' added successfully.

Enter your choice: 2
Enter payer name: Amarnath
Enter expense amount (Rs.): 600
Enter expense purpose/description: Groceries and Milk
Expense recorded: Amarnath paid Rs. 600.00 for Groceries and Milk

Enter your choice: 2
Enter payer name: Rahul
Enter expense amount (Rs.): 300
Enter expense purpose/description: Vegetables
Expense recorded: Rahul paid Rs. 300.00 for Vegetables

Enter your choice: 4
--- Balance Summary ---
Total Group Expenses : Rs. 900.00
Equal Share/Member   : Rs. 300.00
Individual Balances:
  - Amarnath receives Rs. 300.00
  - Rahul is settled.
  - Priya owes Rs. 300.00

Enter your choice: 5
--- Settlement Summary ---
  * Priya pays Rs. 300.00 to Amarnath
```

---

## Expense Calculation & Settlement Logic

1. **Total & Equal Share**:
   - $\text{Total Expenses} = \sum \text{expense.getAmount()}$
   - $\text{Equal Share} = \frac{\text{Total Expenses}}{\text{Number of Members}}$

2. **Net Balance per Member**:
   - $\text{Net Balance} = \text{Total Paid by Member} - \text{Equal Share}$
   - A **positive** balance means the member overpaid and should **receive** money (creditor).
   - A **negative** balance means the member underpaid and **owes** money (debtor).
   - A balance within `±0.01` is treated as **settled** (`0.00`).

3. **Greedy Settlement Algorithm**:
   - Separate members into two lists: **creditors** (`balance >= 0.01`) and **debtors** (`balance <= -0.01`, stored as positive owed amounts).
   - Sort both lists in descending order by amount.
   - Use two pointers (`i` for debtors, `j` for creditors) and transfer $\min(\text{debtorRemaining}[i], \text{creditorRemaining}[j])$.
   - Subtract the transferred amount from both parties and advance whichever pointer reaches `< 0.01` until all balances are settled.
