package com.blooddonor.threads;

import com.blooddonor.model.Donor;

/**
 * Module 5: Creating a Thread by extending the Thread class.
 * Simulates sending emergency SMS/alert notifications to matched donors.
 */
public class EmergencyAlertThread extends Thread {
    private final Donor[] matchedDonors;
    private final String hospitalName;

    public EmergencyAlertThread(String threadName, Donor[] matchedDonors, String hospitalName) {
        super(threadName);
        this.matchedDonors = matchedDonors;
        this.hospitalName = hospitalName;
    }

    @Override
    public void run() {
        System.out.println("[" + getName() + " | Priority: " + getPriority() + "] Starting emergency alerts...");
        for (Donor d : matchedDonors) {
            System.out.println("  -> Alert sent to " + d.getName() + " (" + d.getBloodGroup()
                    + ") at " + d.getPhone() + " for " + hospitalName);
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                System.out.println("[" + getName() + "] Alert thread interrupted.");
            }
        }
        System.out.println("[" + getName() + "] All emergency alerts dispatched.");
    }
}
