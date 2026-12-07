package com.segerapay.user;

import jakarta.validation.constraints.NotBlank;

public class ProfileForm {

    @NotBlank(message = "Name is required.")
    private String name;

    @NotBlank(message = "Phone is required.")
    private String phone;

    public ProfileForm() {
    }

    public ProfileForm(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
