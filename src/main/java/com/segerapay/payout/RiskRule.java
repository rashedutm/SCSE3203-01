package com.segerapay.payout;

/** One fraud rule (proposal 6.2.3). Admins can change threshold, points and enabled. */
public class RiskRule {
    private final String code;
    private final String name;
    private final String description;   // use {t} where the threshold should appear
    private final String unit;
    private double threshold;
    private int points;
    private boolean enabled = true;

    public RiskRule(String code, String name, String description, String unit, double threshold, int points) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.unit = unit;
        this.threshold = threshold;
        this.points = points;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getUnit() { return unit; }
    public double getThreshold() { return threshold; }
    public void setThreshold(double threshold) { this.threshold = threshold; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
