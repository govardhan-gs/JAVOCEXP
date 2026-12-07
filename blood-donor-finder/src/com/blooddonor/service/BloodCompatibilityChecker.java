package com.blooddonor.service;

import com.blooddonor.model.Person;

/**
 * Module 1 & 2: Final utility class encapsulating blood compatibility rules.
 * Demonstrates:
 * - final class (cannot be subclassed)
 * - Traditional switch statement (Module 1)
 * - Type conversion & casting (Module 1)
 */
public final class BloodCompatibilityChecker {

    private BloodCompatibilityChecker() {
        // Prevent instantiation
    }

    public static boolean isValidBloodGroup(String bloodGroup) {
        return Person.isValidBloodGroupFormat(bloodGroup);
    }

    public static boolean isCompatible(String donorGroup, String recipientGroup) {
        if (!isValidBloodGroup(donorGroup) || !isValidBloodGroup(recipientGroup)) {
            return false;
        }
        String d = donorGroup.toUpperCase().trim();
        String r = recipientGroup.toUpperCase().trim();

        if (d.equals("O-")) return true;   // Universal Donor
        if (r.equals("AB+")) return true;  // Universal Recipient

        // Module 1: Traditional switch statement
        switch (r) {
            case "O+":
                return d.equals("O+") || d.equals("O-");
            case "O-":
                return d.equals("O-");
            case "A+":
                return d.equals("A+") || d.equals("A-") || d.equals("O+") || d.equals("O-");
            case "A-":
                return d.equals("A-") || d.equals("O-");
            case "B+":
                return d.equals("B+") || d.equals("B-") || d.equals("O+") || d.equals("O-");
            case "B-":
                return d.equals("B-") || d.equals("O-");
            case "AB-":
                return d.equals("AB-") || d.equals("A-") || d.equals("B-") || d.equals("O-");
            default:
                return false;
        }
    }

    public static int getCompatibilityPriority(String donorGroup, String recipientGroup) {
        if (!isCompatible(donorGroup, recipientGroup)) {
            return -1;
        }
        if (donorGroup.equalsIgnoreCase(recipientGroup)) {
            return 1; // Exact match
        }
        return 2;     // Compatible match
    }

    /**
     * Module 1: Demonstrates type promotion and explicit casting (double -> int).
     */
    public static int calculateMatchPercentage(int matchedCount, int totalDonors) {
        if (totalDonors == 0) return 0;
        double ratio = (double) matchedCount / totalDonors * 100.0;
        return (int) ratio;
    }
}
