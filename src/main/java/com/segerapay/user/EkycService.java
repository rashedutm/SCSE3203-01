package com.segerapay.user;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class EkycService {

    private static final String NOT_SUBMITTED = "Not submitted";

    private final List<EkycSubmission> submissions = new ArrayList<>();
    private int nextSubmissionNumber = 5;

    public EkycService() {
        submissions.add(new EkycSubmission("EKYC001", "customer@segerapay.test", "Nur Aisyah Ahmad",
                "", "", "", NOT_SUBMITTED, null, ""));
        submissions.add(new EkycSubmission("EKYC002", "faridah.amin@segerapay.test", "Faridah Amin",
                "920101-14-1234", "12 Jalan Melati, Kuala Lumpur", "faridah-ic-front.jpg",
                "Pending", LocalDateTime.now().minusDays(1), ""));
        submissions.add(new EkycSubmission("EKYC003", "lim.wei@segerapay.test", "Lim Wei Jian",
                "880723-10-4567", "21 Jalan Merdeka, Johor Bahru", "lim-identity-card.pdf",
                "Verified", LocalDateTime.now().minusDays(3), "Identity details verified."));
        submissions.add(new EkycSubmission("EKYC004", "ahmad.rafi@segerapay.test", "Ahmad Rafi",
                "950214-08-9876", "5 Persiaran Tasik, Ipoh", "rafi-document.jpg",
                "Rejected", LocalDateTime.now().minusDays(2), "The document image is unclear. Please upload a clearer copy."));
    }

    public synchronized Optional<EkycSubmission> getByCustomerEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return submissions.stream()
                .filter(submission -> submission.customerEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    public synchronized EkycSubmission submitEkyc(String customerEmail, String fullName,
                                                    String icNumber, String address, String documentName) {
        String email = requireText(customerEmail, "Customer email").toLowerCase(Locale.ROOT);
        String name = requireText(fullName, "Full name");
        String identityNumber = requireText(icNumber, "IC number");
        String customerAddress = requireText(address, "Address");
        String uploadedDocument = documentName == null ? "" : documentName.trim();
        EkycSubmission existing = getByCustomerEmail(email).orElse(null);

        EkycSubmission submission = new EkycSubmission(
                existing == null ? nextId() : existing.id(),
                email,
                name,
                identityNumber,
                customerAddress,
                uploadedDocument,
                "Pending",
                LocalDateTime.now(),
                ""
        );
        if (existing == null) {
            submissions.add(submission);
        } else {
            replace(submission);
        }
        return submission;
    }

    public synchronized List<EkycSubmission> getAllSubmissions() {
        return List.copyOf(submissions);
    }

    public synchronized Optional<EkycSubmission> getById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return submissions.stream()
                .filter(submission -> submission.id().equals(id))
                .findFirst();
    }

    public synchronized EkycSubmission reviewSubmission(String id, String decision, String remarks) {
        EkycSubmission existing = getById(id)
                .orElseThrow(() -> new IllegalArgumentException("eKYC submission was not found."));
        if (NOT_SUBMITTED.equals(existing.status())) {
            throw new IllegalArgumentException("This customer has not submitted eKYC details.");
        }
        String status;
        if ("approve".equalsIgnoreCase(decision) || "verified".equalsIgnoreCase(decision)) {
            status = "Verified";
        } else if ("reject".equalsIgnoreCase(decision) || "rejected".equalsIgnoreCase(decision)) {
            status = "Rejected";
        } else {
            throw new IllegalArgumentException("Choose Approve or Reject.");
        }

        EkycSubmission reviewed = new EkycSubmission(existing.id(), existing.customerEmail(),
                existing.fullName(), existing.icNumber(), existing.address(), existing.documentName(),
                status, existing.submittedAt(), remarks == null ? "" : remarks.trim());
        replace(reviewed);
        return reviewed;
    }

    private String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    private String nextId() {
        return "EKYC" + String.format(Locale.ROOT, "%03d", nextSubmissionNumber++);
    }

    private void replace(EkycSubmission updated) {
        int index = submissions.indexOf(getById(updated.id()).orElseThrow());
        submissions.set(index, updated);
    }
}
