package com.example.budget;

import java.time.YearMonth;
import java.util.*;

public class BudgetManager {
    // budgets[YearMonth][Category] = amount
    private final Map<YearMonth, EnumMap<Category, Double>> budgets = new HashMap<>();

    public void setBudget(YearMonth ym, Category cat, double amount) {
        if (amount < 0) throw new IllegalArgumentException("Budget cannot be negative");
        budgets.computeIfAbsent(ym, k -> new EnumMap<>(Category.class))
               .put(cat, amount);
    }

    public double getBudget(YearMonth ym, Category cat) {
        var map = budgets.get(ym);
        if (map == null) return 0.0;
        return map.getOrDefault(cat, 0.0);
    }

    public Map<Category, Double> getBudgetsFor(YearMonth ym) {
        var copy = new EnumMap<Category, Double>(Category.class);
        var map = budgets.get(ym);
        if (map != null) copy.putAll(map);
        return copy;
    }

    public void clearAndLoad(Map<YearMonth, EnumMap<Category, Double>> loaded) {
        budgets.clear();
        budgets.putAll(loaded);
    }

    public Map<YearMonth, EnumMap<Category, Double>> snapshot() {
        // deep-ish copy for storage
        Map<YearMonth, EnumMap<Category, Double>> out = new HashMap<>();
        for (var e : budgets.entrySet()) {
            out.put(e.getKey(), new EnumMap<>(e.getValue()));
        }
        return out;
    }
}