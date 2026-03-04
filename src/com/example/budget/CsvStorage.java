package com.example.budget;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class CsvStorage {
    private final Path expensesFile;
    private final Path budgetsFile;

    public CsvStorage(Path expensesFile, Path budgetsFile) {
        this.expensesFile = expensesFile;
        this.budgetsFile = budgetsFile;
    }

   
    public void saveExpenses(Collection<Expense> expenses) throws IOException {
        Files.createDirectories(expensesFile.getParent() == null ? Paths.get(".") : expensesFile.getParent());
        Path tmp = expensesFile.resolveSibling(expensesFile.getFileName() + ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            // id,date,amount,category,description
            bw.write("id,date,amount,category,description\n");
            for (Expense e : expenses) {
                bw.write(String.format("%d,%s,%.2f,%s,%s%n",
                        e.getId(),
                        e.getDate(),
                        e.getAmount(),
                        e.getCategory().name(),
                        csv(e.getDescription())));
            }
        }
        moveAtomically(tmp, expensesFile);
    }

    public List<Expense> loadExpenses() throws IOException {
        List<Expense> out = new ArrayList<>();
        if (!Files.exists(expensesFile)) return out;
        try (BufferedReader br = Files.newBufferedReader(expensesFile, StandardCharsets.UTF_8)) {
            String header = br.readLine(); // skip
            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = parseCsv(line, 5);
                int id = Integer.parseInt(cols[0]);
                LocalDate date = LocalDate.parse(cols[1]);
                double amount = Double.parseDouble(cols[2]);
                Category cat = Category.valueOf(cols[3]);
                String desc = uncsv(cols[4]);
                out.add(new Expense(id, date, amount, cat, desc));
            }
        }
        return out;
    }


    public void saveBudgets(Map<YearMonth, EnumMap<Category, Double>> budgets) throws IOException {
        Files.createDirectories(budgetsFile.getParent() == null ? Paths.get(".") : budgetsFile.getParent());
        Path tmp = budgetsFile.resolveSibling(budgetsFile.getFileName() + ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            // yearMonth,category,amount
            bw.write("yearMonth,category,amount\n");
            List<Map.Entry<YearMonth, EnumMap<Category, Double>>> entries = new ArrayList<>(budgets.entrySet());
            entries.sort(Map.Entry.comparingByKey());
            for (var e : entries) {
                YearMonth ym = e.getKey();
                EnumMap<Category, Double> map = e.getValue();
                for (var ce : map.entrySet()) {
                    bw.write(String.format("%s,%s,%.2f%n", ym, ce.getKey().name(), ce.getValue()));
                }
            }
        }
        moveAtomically(tmp, budgetsFile);
    }

    public Map<YearMonth, EnumMap<Category, Double>> loadBudgets() throws IOException {
        Map<YearMonth, EnumMap<Category, Double>> out = new HashMap<>();
        if (!Files.exists(budgetsFile)) return out;
        try (BufferedReader br = Files.newBufferedReader(budgetsFile, StandardCharsets.UTF_8)) {
            String header = br.readLine(); // skip
            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = parseCsv(line, 3);
                YearMonth ym = YearMonth.parse(cols[0]);
                Category cat = Category.valueOf(cols[1]);
                double amount = Double.parseDouble(cols[2]);
                out.computeIfAbsent(ym, k -> new EnumMap<>(Category.class)).put(cat, amount);
            }
        }
        return out;
    }

    // ---------- Helpers ----------
    private static String csv(String s) {
        if (s == null) return "";
        boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String out = s.replace("\"", "\"\"");
        return needQuotes ? "\"" + out + "\"" : out;
    }

    private static String uncsv(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    private static String[] parseCsv(String line, int expectedCols) throws IOException {
        List<String> cols = new ArrayList<>(expectedCols);
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"'); i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    cols.add(cur.toString());
                    cur.setLength(0);
                } else {
                    cur.append(c);
                }
            }
        }
        cols.add(cur.toString());
        if (cols.size() != expectedCols) throw new IOException("Invalid CSV: " + line);
        return cols.toArray(new String[0]);
    }

    private static void moveAtomically(Path tmp, Path target) throws IOException {
        try {
            Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public Path getExpensesPath() { return expensesFile; }
    public Path getBudgetsPath() { return budgetsFile; }
}
