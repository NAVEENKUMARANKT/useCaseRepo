package com.example.budget;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class ExpenseManager {
    private final Map<Integer, Expense> expenses = new HashMap<>();
    private int nextId = 1;

    public Expense add(LocalDate date, double amount, Category category, String description) {
        Expense e = new Expense(nextId++, date, amount, category, description);
        expenses.put(e.getId(), e);
        return e;
    }

    public boolean remove(int id) {
        return expenses.remove(id) != null;
    }

    public Optional<Expense> find(int id) {
        return Optional.ofNullable(expenses.get(id));
    }

    public List<Expense> listForMonth(YearMonth ym) {
        return expenses.values().stream()
                .filter(e -> YearMonth.from(e.getDate()).equals(ym))
                .sorted(Comparator.comparing(Expense::getDate).thenComparing(Expense::getId))
                .collect(Collectors.toList());
    }

    public Map<Category, Double> totalsByCategory(YearMonth ym) {
        Map<Category, Double> map = new EnumMap<>(Category.class);
        for (Expense e : listForMonth(ym)) {
            map.merge(e.getCategory(), e.getAmount(), Double::sum);
        }
        return map;
    }

    public double totalForMonth(YearMonth ym) {
        return listForMonth(ym).stream().mapToDouble(Expense::getAmount).sum();
    }

    public Collection<Expense> all() {
        return Collections.unmodifiableCollection(expenses.values());
    }

    public void clearAndLoad(Collection<Expense> loaded) {
        expenses.clear();
        int maxId = 0;
        for (Expense e : loaded) {
            expenses.put(e.getId(), e);
            maxId = Math.max(maxId, e.getId());
        }
        nextId = maxId + 1;
    }
}