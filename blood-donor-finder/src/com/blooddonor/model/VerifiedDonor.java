package com.blooddonor.model;

import com.blooddonor.exceptions.InvalidAgeException;
import com.blooddonor.exceptions.InvalidBloodGroupException;

/**
 * Module 3: Multilevel Inheritance Hierarchy (Person -> Donor -> VerifiedDonor).
 * Demonstrates:
 * - Multilevel Inheritance
 * - Constructor execution order (Person -> Donor -> VerifiedDonor)
 * - final method (cannot be overridden by any further subclass)
 */
public class VerifiedDonor extends Donor {
    private final String verificationId;
    private int totalDonations;

    public VerifiedDonor(String id, String name, int age, String phone, String city, String bloodGroup,
                         AvailabilityStatus status, String lastDonatedDate,
                         String verificationId, int totalDonations)
            throws InvalidAgeException, InvalidBloodGroupException {
        super(id, name, age, phone, city, bloodGroup, status, lastDonatedDate);
        this.verificationId = verificationId;
        this.totalDonations = totalDonations;
    }

    public String getVerificationId() {
        return verificationId;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    // Module 2 & 3: final method cannot be overridden
    public final String getBadge() {
        return "[VERIFIED: " + verificationId + " | Donations: " + totalDonations + "]";
    }

    @Override
    public String getRole() {
        return "Verified " + super.getRole();
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("         -> " + getBadge());
    }
}
