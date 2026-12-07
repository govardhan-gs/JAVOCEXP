package com.blooddonor.service;

import com.blooddonor.model.Donor;
import com.blooddonor.model.Person;

/**
 * Module 3: Interface demonstrating:
 * - Abstract methods
 * - Default interface method
 * - Static method in an interface
 * - Private interface method
 */
public interface SearchStrategy {
    // Abstract methods
    Donor[] search(Donor[] donors, int count, String requiredBloodGroup);
    String getStrategyName();

    // Module 3: Default interface method (calls private helper method)
    default void logSearchSummary(String requiredBloodGroup, int matchCount) {
        String formatted = formatLogLine(getStrategyName(), requiredBloodGroup, matchCount);
        System.out.println(formatted);
    }

    // Module 3: Static method in an interface
    static boolean isQueryValid(String bloodGroup) {
        return Person.isValidBloodGroupFormat(bloodGroup);
    }

    // Module 3: Private interface method (used internally by default method)
    private String formatLogLine(String strategy, String bloodGroup, int count) {
        return "[Search Log] Strategy: " + strategy + " | Target: " + bloodGroup + " | Matches: " + count;
    }
}
