package com.example.todo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * CSV storage (no external libraries).
 * Header: id,title,description,status,dueDate,priority
 * - Strings quoted as needed, quotes escaped by doubling.
 * - dueDate may be empty.
 */
public class CsvStorage {
    private final Path file;

    public CsvStorage(Path file) {
        this.file = file;
    }

    public void save(Collection<Task> tasks) throws IOException {
        Files.createDirectories(file.getParent() == null ? Paths.get(".") : file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            bw.write("id,title,description,status,dueDate,priority\n");
            for (Task t : tasks) {
                String due = t.getDueDate() == null ? "" : t.getDueDate().toString();
                String line = String.join(",",
                        String.valueOf(t.getId()),
                        csv(t.getTitle()),
                        csv(t.getDescription()),
                        t.getStatus().name(),
                        csv(due),
                        t.getPriority().name());
                bw.write(line);
                bw.write("\n");
            }
        }

        try {
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public List<Task> load() throws IOException {
        List<Task> out = new ArrayList<>();
        if (!Files.exists(file)) return out;

        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = parseCsv(line, 6);
                int id = Integer.parseInt(cols[0]);
                String title = uncsv(cols[1]);
                String desc = uncsv(cols[2]);
                TaskStatus status = TaskStatus.valueOf(cols[3]);
                String dueStr = uncsv(cols[4]).trim();
                LocalDate due = dueStr.isEmpty() ? null : LocalDate.parse(dueStr);
                Priority pri = Priority.valueOf(cols[5]);

                Task t = new Task(id, title, desc, due, pri);
                if (status == TaskStatus.DONE) t.markDone();
                out.add(t);
            }
        }
        return out;
    }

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
                        cur.append('"'); i++; // escaped quote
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
        if (cols.size() != expectedCols) {
            throw new IOException("Invalid CSV line, expected " + expectedCols + " columns: " + line);
        }
        return cols.toArray(new String[0]);
    }

    public Path getPath() {
        return file;
    }
}