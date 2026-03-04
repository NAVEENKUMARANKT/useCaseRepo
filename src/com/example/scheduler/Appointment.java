package com.example.scheduler;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** A booked appointment for a client with a staff member and service. */
public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int staffId;
    private final int serviceId;
    private final String clientName;
    private final LocalDateTime start;   // inclusive
    private final LocalDateTime end;     // exclusive

    public Appointment(int id, int staffId, int serviceId, String clientName,
                       LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) throw new IllegalArgumentException("End must be after start");
        this.id = id;
        this.staffId = staffId;
        this.serviceId = serviceId;
        this.clientName = Objects.requireNonNull(clientName);
        this.start = Objects.requireNonNull(start);
        this.end = Objects.requireNonNull(end);
    }

    public int getId() { return id; }
    public int getStaffId() { return staffId; }
    public int getServiceId() { return serviceId; }
    public String getClientName() { return clientName; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }

    public boolean overlaps(LocalDateTime s, LocalDateTime e) {
        // Two intervals [start,end) and [s,e) overlap if start < e AND s < end
        return start.isBefore(e) && s.isBefore(end);
    }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("#%d Staff:%d Service:%d Client:%s %s-%s",
                id, staffId, serviceId, clientName, start.format(f), end.format(f));
    }
}