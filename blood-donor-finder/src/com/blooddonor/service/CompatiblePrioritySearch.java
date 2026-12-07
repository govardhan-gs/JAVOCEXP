package com.blooddonor.service;

import com.blooddonor.model.AvailabilityStatus;
import com.blooddonor.model.Donor;

/**
 * Module 1 & 3: Implements SearchStrategy for compatible donors sorted by priority using arrays.
 * Priority 1 (Exact Match) comes before Priority 2 (Compatible Match, e.g., O-).
 */
public class CompatiblePrioritySearch implements SearchStrategy {

    @Override
    public Donor[] search(Donor[] donors, int count, String requiredBloodGroup) {
        Donor[] temp = new Donor[count];
        int matchCount = 0;

        for (int i = 0; i < count; i++) {
            Donor d = donors[i];
            if (d == null || d.getStatus() != AvailabilityStatus.AVAILABLE) {
                continue;
            }
            if (BloodCompatibilityChecker.isCompatible(d.getBloodGroup(), requiredBloodGroup)) {
                temp[matchCount++] = d;
            }
        }

        Donor[] result = new Donor[matchCount];
        for (int i = 0; i < matchCount; i++) {
            result[i] = temp[i];
        }

        // Bubble sort by compatibility priority (1 before 2)
        for (int i = 0; i < matchCount - 1; i++) {
            for (int j = 0; j < matchCount - i - 1; j++) {
                int p1 = BloodCompatibilityChecker.getCompatibilityPriority(result[j].getBloodGroup(), requiredBloodGroup);
                int p2 = BloodCompatibilityChecker.getCompatibilityPriority(result[j + 1].getBloodGroup(), requiredBloodGroup);
                if (p1 > p2) {
                    Donor swap = result[j];
                    result[j] = result[j + 1];
                    result[j + 1] = swap;
                }
            }
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "Compatible Blood Group Search (Sorted by Priority)";
    }
}
