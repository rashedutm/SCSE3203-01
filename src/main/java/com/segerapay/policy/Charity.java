package com.segerapay.policy;

import java.time.LocalDate;

public class Charity {
    private final String id;
    private String name;
    private String registrationNumber;
    private String category;
    private String location;
    private String description;
    private LocalDate approvedOn;
    private boolean active;

    public Charity(String id, String name, String registrationNumber, String category, String location,
                   String description, LocalDate approvedOn, boolean active) {
        this.id = id;
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.category = category;
        this.location = location;
        this.description = description;
        this.approvedOn = approvedOn;
        this.active = active;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getApprovedOn() { return approvedOn; }
    public void setApprovedOn(LocalDate approvedOn) { this.approvedOn = approvedOn; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
