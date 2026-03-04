package com.example.scheduler;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/** Minimal CSV persistence for services, staff, appointments. */
public class CsvStorage {
    private final Path servicesFile;
    private final Path staffFile;
    private final Path apptsFile;

    public CsvStorage(Path servicesFile, Path staffFile, Path apptsFile) {
        this.servicesFile = servicesFile;
        this.staffFile = staffFile;
        this.apptsFile = apptsFile;
    }

    // ---- Save ----
    public void save(Collection<ServiceType> services, Collection<Staff> staff, Collection<Appointment> appts) throws IOException {
        Files.createDirectories(servicesFile.getParent() == null ? Paths.get(".") : servicesFile.getParent());

        // Services: id,name,duration
        writeLines(servicesFile, w -> {
            w.write("id,name,duration\n");
            for (ServiceType s : services) {
                w.write(s.getId() + "," + csv(s.getName()) + "," + s.getDurationMinutes() + "\n");
            }
        });

        // Staff: id,name
        writeLines(staffFile, w -> {
            w.write("id,name\n");
            for (Staff t : staff) {
                w.write(t.getId() + "," + csv(t.getName()) + "\n");
            }
        });

        // Appointments: id,staffId,serviceId,clientName,startISO,endISO
        writeLines(apptsFile, w -> {
            w.write("id,staffId,serviceId,clientName,start,end\n");
            for (Appointment a : appts) {
                w.write(String.format("%d,%d,%d,%s,%s,%s%n",
                        a.getId(), a.getStaffId(), a.getServiceId(), csv(a.getClientName()),
                        a.getStart(), a.getEnd()));
            }
        });
    }

    // ---- Load ----
    public List<ServiceType> loadServices() throws IOException {
        List<ServiceType> out = new ArrayList<>();
        if (!Files.exists(servicesFile)) return out;
        try (BufferedReader br = Files.newBufferedReader(servicesFile, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] c = parseCsv(line, 3);
                out.add(new ServiceType(Integer.parseInt(c[0]), uncsv(c[1]), Integer.parseInt(c[2])));
            }
        }
        return out;
    }

    public List<Staff> loadStaff() throws IOException {
        List<Staff> out = new ArrayList<>();
        if (!Files.exists(staffFile)) return out;
        try (BufferedReader br = Files.newBufferedReader(staffFile, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] c = parseCsv(line, 2);
                out.add(new Staff(Integer.parseInt(c[0]), uncsv(c[1])));
            }
        }
        return out;
    }

    public List<Appointment> loadAppointments() throws IOException {
        List<Appointment> out = new ArrayList<>();
        if (!Files.exists(apptsFile)) return out;
        try (BufferedReader br = Files.newBufferedReader(apptsFile, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] c = parseCsv(line, 6);
                int id = Integer.parseInt(c[0]);
                int staffId = Integer.parseInt(c[1]);
                int serviceId = Integer.parseInt(c[2]);
                String client = uncsv(c[3]);
                LocalDateTime start = LocalDateTime.parse(c[4]);
                LocalDateTime end = LocalDateTime.parse(c[5]);
                out.add(new Appointment(id, staffId, serviceId, client, start, end));
            }
        }
        return out;
    }

    // ---- Helpers ----
    private static void writeLines(Path file, IOConsumer<BufferedWriter> writer) throws IOException {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try (BufferedWriter bw = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            writer.accept(bw);
        }
        try {
            Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String csv(String s) {
        if (s == null) return "";
        boolean quotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String t = s.replace("\"", "\"\"");
        return quotes ? "\"" + t + "\"" : t;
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
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQuotes = false;
                } else cur.append(c);
            } else {
                if (c == '"') inQuotes = true;
                else if (c == ',') { cols.add(cur.toString()); cur.setLength(0); }
                else cur.append(c);
            }
        }
        cols.add(cur.toString());
        if (cols.size() != expectedCols) throw new IOException("Invalid CSV: " + line);
        return cols.toArray(new String[0]);
    }

    @FunctionalInterface
    private interface IOConsumer<T> { void accept(T t) throws IOException; }

    public Path getServicesPath() { return servicesFile; }
    public Path getStaffPath() { return staffFile; }
    public Path getApptsPath() { return apptsFile; }
}