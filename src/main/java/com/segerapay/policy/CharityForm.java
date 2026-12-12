package com.segerapay.policy;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CharityForm {
    @NotBlank(message = "Please enter a charity name")
    @Size(max = 100, message = "Charity name must be 100 characters or fewer")
    private String name;

    @NotBlank(message = "Please enter a registration number")
    @Size(max = 50, message = "Registration number must be 50 characters or fewer")
    private String registrationNumber;

    @NotBlank(message = "Please enter a category")
    @Size(max = 60, message = "Category must be 60 characters or fewer")
    private String category;

    @NotBlank(message = "Please enter a location")
    @Size(max = 100, message = "Location must be 100 characters or fewer")
    private String location;

    @NotBlank(message = "Please enter a description")
    @Size(max = 500, message = "Description must be 500 characters or fewer")
    private String description;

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
}
