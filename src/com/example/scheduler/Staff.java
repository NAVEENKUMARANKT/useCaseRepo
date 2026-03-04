package com.example.scheduler;

import java.io.Serializable;
import java.util.Objects;

/** A staff member who can perform appointments. */
public class Staff implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String name;

    public Staff(int id, String name) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
    }

    public int getId() { return id; }
    public String getName() { return name; }

    public void setName(String name) { this.name = Objects.requireNonNull(name); }

    @Override
    public String toString() {
        return String.format("#%d %s", id, name);
    }
}