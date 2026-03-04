package com.example.budget;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        Path expensesPath = Paths.get("data", "expenses.csv");
        Path budgetsPath  = Paths.get("data", "budgets.csv");

        CsvStorage storage = new CsvStorage(expensesPath, budgetsPath);
        ExpenseManager expenseManager = new ExpenseManager();
        BudgetManager budgetManager = new BudgetManager();
        ReportService reportService = new ReportService();

        // Load existing data
        try {
            var expenses = storage.loadExpenses();
            expenseManager.clearAndLoad(expenses);
            var budgets = storage.loadBudgets();
            budgetManager.clearAndLoad(budgets);
            System.out.println("✓ Loaded " + expenses.size() + " expense(s) from " + storage.getExpensesPath().toAbsolutePath());
            System.out.println("✓ Loaded budgets from " + storage.getBudgetsPath().toAbsolutePath());
        } catch (Exception e) {
            System.out.println("Starting fresh: " + e.getMessage());
        }

        try (Scanner sc = new Scanner(System.in)) {
            loop(sc, expenseManager, budgetManager, storage, reportService);
        }
    }

    private static void loop(Scanner sc, ExpenseManager em, BudgetManager bm, CsvStorage storage, ReportService rs) {
        while (true) {
            System.out.println("\n--- Personal Budget Category Calculator ---");
            System.out.println("1) Add expense");
            System.out.println("2) Delete expense");
            System.out.println("3) List expenses for month");
            System.out.println("4) Set budget for month & category");
            System.out.println("5) Show monthly summary");
            System.out.println("6) Save");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1": addExpense(sc, em); break;
                    case "2": deleteExpense(sc, em); break;
                    case "3": listExpenses(sc, em); break;
                    case "4": setBudget(sc, bm); break;
                    case "5": showSummary(sc, em, bm, rs); break;
                    case "6": save(storage, em, bm); break;
                    case "0":
                        save(storage, em, bm); // auto-save on exit
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static void addExpense(Scanner sc, ExpenseManager em) {
        System.out.print("Date (yyyy-mm-dd, blank=today): ");
        String ds = sc.nextLine().trim();
        LocalDate date = ds.isEmpty() ? LocalDate.now() : LocalDate.parse(ds);

        System.out.print("Amount (e.g., 250.50): ");
        double amount = Double.parseDouble(sc.nextLine().trim());
        if (amount <= 0) { System.out.println("Amount must be > 0"); return; }

        System.out.print("Category " + java.util.Arrays.toString(Category.values()) + ": ");
        Category cat = Category.valueOf(sc.nextLine().trim().toUpperCase());

        System.out.print("Description (optional): ");
        String desc = sc.nextLine();

        var e = em.add(date, amount, cat, desc);
        System.out.println("Added: " + e);
    }

    private static void deleteExpense(Scanner sc, ExpenseManager em) {
        System.out.print("Expense ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Confirm (y/N): ");
        if (!"y".equalsIgnoreCase(sc.nextLine().trim())) { System.out.println("Cancelled."); return; }
        System.out.println(em.remove(id) ? "Deleted." : "Not found.");
    }

    private static YearMonth askYearMonth(Scanner sc) {
        System.out.print("Month (yyyy-mm, blank=current): ");
        String ms = sc.nextLine().trim();
        return ms.isEmpty() ? YearMonth.now() : YearMonth.parse(ms);
    }

    private static void listExpenses(Scanner sc, ExpenseManager em) {
        YearMonth ym = askYearMonth(sc);
        List<Expense> list = em.listForMonth(ym);
        if (list.isEmpty()) {
            System.out.println("(no expenses for " + ym + ")");
            return;
        }
        System.out.println("ID  | Date       | Amount    | Category       | Description");
        System.out.println("----+------------+-----------+----------------+------------------------------");
        for (Expense e : list) {
            System.out.printf("%-4d| %-10s | %9.2f | %-14s | %s%n",
                    e.getId(), e.getDate(), e.getAmount(), e.getCategory(), e.getDescription());
        }
        System.out.printf("Total for %s: ₹%,.2f%n", ym, em.totalForMonth(ym));
    }

    private static void setBudget(Scanner sc, BudgetManager bm) {
        YearMonth ym = askYearMonth(sc);
        System.out.print("Category " + java.util.Arrays.toString(Category.values()) + ": ");
        Category cat = Category.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Budget amount (e.g., 5000): ");
        double amt = Double.parseDouble(sc.nextLine().trim());
        if (amt < 0) { System.out.println("Budget cannot be negative"); return; }
        bm.setBudget(ym, cat, amt);
        System.out.println("Budget set for " + ym + " | " + cat + " = ₹" + String.format("%,.2f", amt));
    }

    private static void showSummary(Scanner sc, ExpenseManager em, BudgetManager bm, ReportService rs) {
        YearMonth ym = askYearMonth(sc);
        rs.printMonthlySummary(em, bm, ym);
    }

    private static void save(CsvStorage storage, ExpenseManager em, BudgetManager bm) {
        try {
            storage.saveExpenses(em.all());
            storage.saveBudgets(bm.snapshot());
            System.out.println("✓ Saved to\n  " + storage.getExpensesPath().toAbsolutePath() +
                               "\n  " + storage.getBudgetsPath().toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }
}