package com.kerbside.model;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class Pickup {
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("d MMM, HH:mm");
    private final int id, binId; private final String binName, zone, driver, note, status; private final long createdAt, doneAt;
    public Pickup(int id, int binId, String binName, String zone, String driver, String note, String status, long createdAt, long doneAt) {
        this.id = id; this.binId = binId; this.binName = binName; this.zone = zone; this.driver = driver; this.note = note == null ? "" : note;
        this.status = status; this.createdAt = createdAt; this.doneAt = doneAt;
    }
    public int getId() { return id; }
    public int getBinId() { return binId; }
    public String getBinName() { return binName; }
    public String getZone() { return zone; }
    public String getDriver() { return driver; }
    public String getNote() { return note; }
    public boolean isDone() { return "DONE".equals(status); }
    public String getCreated() { return fmt(createdAt); }
    public String getCompleted() { return doneAt > 0 ? fmt(doneAt) : ""; }
    private static String fmt(long ms) { return Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(F); }
}
