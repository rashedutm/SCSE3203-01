package com.segerapay.policy;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CharityService {
    private final List<Charity> charities = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger sequence = new AtomicInteger();

    public CharityService() {
        addSeed("Pendidikan Harapan", "ROS-2020-001234", "Education", "Kuala Lumpur",
                "Learning materials, tuition and digital access for underserved students.", LocalDate.of(2026, 1, 12), true);
        addSeed("Sihat Untuk Semua", "ROS-2019-004321", "Healthcare", "Johor Bahru",
                "Community health screening and medical support for low-income families.", LocalDate.of(2026, 1, 20), true);
        addSeed("Bakti Alam Malaysia", "ROS-2021-007890", "Environment", "Selangor",
                "River restoration, tree planting and environmental education programmes.", LocalDate.of(2026, 2, 3), true);
        addSeed("Rumah Kasih", "ROS-2018-009876", "Community Welfare", "Penang",
                "Temporary accommodation and daily essentials for families in crisis.", LocalDate.of(2025, 11, 15), false);
    }

    public List<Charity> findAll() {
        return List.copyOf(charities);
    }

    public List<Charity> findActive() {
        return charities.stream().filter(Charity::isActive).toList();
    }

    public Optional<Charity> findById(String id) {
        return charities.stream().filter(c -> c.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<Charity> search(String q, Boolean active) {
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return charities.stream()
                .filter(c -> term.isEmpty() || c.getId().toLowerCase(Locale.ROOT).contains(term)
                        || c.getName().toLowerCase(Locale.ROOT).contains(term)
                        || c.getCategory().toLowerCase(Locale.ROOT).contains(term))
                .filter(c -> active == null || c.isActive() == active)
                .toList();
    }

    public Charity create(CharityForm form) {
        Charity charity = new Charity(nextId(), form.getName().trim(), form.getRegistrationNumber().trim(),
                form.getCategory().trim(), form.getLocation().trim(), form.getDescription().trim(), LocalDate.now(), true);
        charities.add(charity);
        return charity;
    }

    public void update(Charity charity, CharityForm form) {
        charity.setName(form.getName().trim());
        charity.setRegistrationNumber(form.getRegistrationNumber().trim());
        charity.setCategory(form.getCategory().trim());
        charity.setLocation(form.getLocation().trim());
        charity.setDescription(form.getDescription().trim());
    }

    public void setActive(Charity charity, boolean active) {
        charity.setActive(active);
    }

    private void addSeed(String name, String registrationNumber, String category, String location,
                         String description, LocalDate approvedOn, boolean active) {
        charities.add(new Charity(nextId(), name, registrationNumber, category, location, description, approvedOn, active));
    }

    private String nextId() {
        return "CHA-" + String.format("%03d", sequence.incrementAndGet());
    }
}
