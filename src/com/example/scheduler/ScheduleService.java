package com.example.scheduler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/** Core scheduling logic: add services/staff, book/cancel, list, conflict checks. */
public class ScheduleService {
    private final Map<Integer, ServiceType> services = new HashMap<>();
    private final Map<Integer, Staff> staff = new HashMap<>();
    private final Map<Integer, Appointment> appts = new HashMap<>();

    private int nextServiceId = 1;
    private int nextStaffId = 1;
    private int nextApptId = 1;

    // Business hours (simple): 09:00–18:00
    private final LocalTime OPEN = LocalTime.of(9, 0);
    private final LocalTime CLOSE = LocalTime.of(18, 0);

    // ----- Services & Staff -----
    public ServiceType addService(String name, int durationMinutes) {
        ServiceType s = new ServiceType(nextServiceId++, name, durationMinutes);
        services.put(s.getId(), s);
        return s;
    }

    public Staff addStaff(String name) {
        Staff st = new Staff(nextStaffId++, name);
        staff.put(st.getId(), st);
        return st;
    }

    public Collection<ServiceType> listServices() { return services.values(); }
    public Collection<Staff> listStaff() { return staff.values(); }
    public Optional<ServiceType> getService(int id) { return Optional.ofNullable(services.get(id)); }
    public Optional<Staff> getStaff(int id) { return Optional.ofNullable(staff.get(id)); }

    // ----- Appointments -----
    public Appointment book(int staffId, int serviceId, String clientName, LocalDateTime start) {
        Staff st = staff.get(staffId);
        ServiceType svc = services.get(serviceId);
        if (st == null) throw new IllegalArgumentException("Invalid staffId");
        if (svc == null) throw new IllegalArgumentException("Invalid serviceId");

        // Business hours constraint
        if (start.toLocalTime().isBefore(OPEN)) throw new IllegalArgumentException("Before opening hours");
        LocalDateTime end = start.plusMinutes(svc.getDurationMinutes());
        if (!end.toLocalDate().equals(start.toLocalDate()) || end.toLocalTime().isAfter(CLOSE)) {
            throw new IllegalArgumentException("Exceeds business hours");
        }

        // Conflict check (per staff)
        for (Appointment a : appts.values()) {
            if (a.getStaffId() == staffId && a.overlaps(start, end)) {
                throw new IllegalStateException("Conflict: Staff already booked for that slot");
            }
        }

        Appointment ap = new Appointment(nextApptId++, staffId, serviceId, clientName, start, end);
        appts.put(ap.getId(), ap);
        return ap;
    }

    public boolean cancel(int appointmentId) {
        return appts.remove(appointmentId) != null;
    }

    public List<Appointment> listDay(LocalDate day) {
        return appts.values().stream()
                .filter(a -> a.getStart().toLocalDate().equals(day))
                .sorted(Comparator.comparing(Appointment::getStart))
                .collect(Collectors.toList());
    }

    public Collection<Appointment> allAppointments() {
        return Collections.unmodifiableCollection(appts.values());
    }

    public void clearAndLoad(Collection<ServiceType> svc, Collection<Staff> stf, Collection<Appointment> aps) {
        services.clear(); staff.clear(); appts.clear();
        int maxS = 0, maxT = 0, maxA = 0;
        for (ServiceType s : svc) { services.put(s.getId(), s); maxS = Math.max(maxS, s.getId()); }
        for (Staff s : stf) { staff.put(s.getId(), s); maxT = Math.max(maxT, s.getId()); }
        for (Appointment a : aps) { appts.put(a.getId(), a); maxA = Math.max(maxA, a.getId()); }
        nextServiceId = maxS + 1;
        nextStaffId = maxT + 1;
        nextApptId = maxA + 1;
    }
}
