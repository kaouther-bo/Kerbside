package com.kerbside.model;

/** A bin plus its latest real reading and learned fill rate. Current fill is projected forward from the last reading. */
public class Bin {
    private final int id, capacityL;
    private final String name, zone, type, apiKey;
    private final double lat, lng;
    private Integer lastFill; private long lastTs; private double rate = -1;

    public Bin(int id, String name, String zone, String type, double lat, double lng, int capacityL, String apiKey) {
        this.id = id; this.name = name; this.zone = zone; this.type = type; this.lat = lat; this.lng = lng; this.capacityL = capacityL; this.apiKey = apiKey;
    }
    public void setReading(int fill, long ts, double rate) { this.lastFill = fill; this.lastTs = ts; this.rate = rate; }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getZone() { return zone; }
    public String getType() { return type; }
    public double getLat() { return lat; }
    public double getLng() { return lng; }
    public int getCapacityL() { return capacityL; }
    public String getApiKey() { return apiKey; }
    public boolean isHasData() { return lastFill != null; }
    public double getRate() { return rate; }
    public String getRateLabel() { return rate > 0 ? String.format("%.1f%% per hour", rate) : rate == 0 ? "Not filling" : "Learning"; }

    public int getFill() {
        if (lastFill == null) return 0;
        if (rate <= 0) return lastFill;
        double h = (System.currentTimeMillis() - lastTs) / 3_600_000.0;
        return (int) Math.min(100, Math.max(lastFill, Math.round(lastFill + rate * h)));
    }
    public double getHoursToFull() { return (lastFill == null || rate <= 0) ? -1 : (getFill() >= 100 ? 0 : (100 - getFill()) / rate); }
    public String getEta() {
        if (lastFill == null) return "No readings yet";
        if (getFill() >= 100) return "Full now";
        if (rate < 0) return "Learning";
        if (rate == 0) return "Not filling";
        double h = getHoursToFull();
        return h < 1 ? "Under 1 h" : h < 48 ? "About " + Math.round(h) + " h" : "About " + Math.round(h / 24) + " days";
    }
    public String getStatus() { if (lastFill == null) return "nodata"; int f = getFill(); return f >= 85 ? "critical" : f >= 60 ? "warning" : "ok"; }
    public String getStatusLabel() { switch (getStatus()) { case "critical": return "Collect now"; case "warning": return "Filling up"; case "ok": return "Healthy"; default: return "No data"; } }
    public double getPriority() { return getFill() + (rate > 0 ? rate * 6 : 0); }
    public boolean isStale() { return lastFill != null && System.currentTimeMillis() - lastTs > 24 * 3_600_000L; }
    public String getLastSeen() {
        if (lastFill == null) return "Never";
        long m = (System.currentTimeMillis() - lastTs) / 60_000;
        return m < 1 ? "Just now" : m < 60 ? m + " min ago" : m < 1440 ? m / 60 + " h ago" : m / 1440 + " days ago";
    }
}
