package com.example.scheduler;

import java.io.Serializable;
import java.util.Objects;

/** A service offered by the clinic/salon (e.g., "Haircut 30m", "Cleaning 45m"). */
public class ServiceType implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String name;
    private int durationMinutes;

    public ServiceType(int id, String name, int durationMinutes) {
        if (durationMinutes <= 0) throw new IllegalArgumentException("Duration must be > 0");
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.durationMinutes = durationMinutes;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getDurationMinutes() { return durationMinutes; }

    public void setName(String name) { this.name = Objects.requireNonNull(name); }
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) throw new IllegalArgumentException("Duration must be > 0");
        this.durationMinutes = durationMinutes;
    }

    @Override
    public String toString() {
        return String.format("#%d %s (%d min)", id, name, durationMinutes);
    }
}