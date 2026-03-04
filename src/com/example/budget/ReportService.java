package com.example.budget;

import java.time.YearMonth;
import java.util.EnumMap;
import java.util.Map;

public class ReportService {

    public void printMonthlySummary(ExpenseManager em, BudgetManager bm, YearMonth ym) {
        System.out.println("\n=== Summary for " + ym + " ===");

        Map<Category, Double> spent = em.totalsByCategory(ym);
        Map<Category, Double> budgets = new EnumMap<>(Category.class);
        budgets.putAll(bm.getBudgetsFor(ym));

        double totalSpent = 0;
        double totalBudget = 0;

        System.out.println(String.format("%-15s %12s %12s %12s %s",
                "Category", "Budget", "Spent", "Remaining", "Status"));
        System.out.println("-----------------------------------------------------------------------");

        for (Category c : Category.values()) {
            double b = budgets.getOrDefault(c, 0.0);
            double s = spent.getOrDefault(c, 0.0);
            double r = b - s;
            totalBudget += b;
            totalSpent += s;
            String status = (b == 0 && s == 0) ? "-" : (r < 0 ? "OVER" : "OK");
            System.out.println(String.format("%-15s %12.2f %12.2f %12.2f %s", c, b, s, r, status));
        }
        System.out.println("-----------------------------------------------------------------------");
        System.out.println(String.format("%-15s %12.2f %12.2f %12.2f",
                "TOTAL", totalBudget, totalSpent, totalBudget - totalSpent));
    }
}