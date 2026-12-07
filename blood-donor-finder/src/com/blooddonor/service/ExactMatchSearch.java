package com.blooddonor.service;

import com.blooddonor.model.AvailabilityStatus;
import com.blooddonor.model.Donor;

/**
 * Module 1 & 3: Implements SearchStrategy for exact blood group matches using arrays.
 */
public class ExactMatchSearch implements SearchStrategy {

    @Override
    public Donor[] search(Donor[] donors, int count, String requiredBloodGroup) {
        Donor[] temp = new Donor[count];
        int matchCount = 0;

        for (int i = 0; i < count; i++) {
            Donor d = donors[i];
            if (d == null || d.getStatus() != AvailabilityStatus.AVAILABLE) {
                continue; // Module 1: jump statement (continue)
            }
            if (d.getBloodGroup().equalsIgnoreCase(requiredBloodGroup.trim())) {
                temp[matchCount++] = d;
            }
        }

        Donor[] result = new Donor[matchCount];
        for (int i = 0; i < matchCount; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "Exact Blood Group Match";
    }
}
