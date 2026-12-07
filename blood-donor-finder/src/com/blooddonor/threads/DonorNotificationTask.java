package com.blooddonor.threads;

import com.blooddonor.model.Donor;

/**
 * Module 5: Creating a Thread using the Runnable interface + Synchronization (synchronized block).
 * Demonstrates multiple threads safely logging notifications using a shared lock object.
 */
public class DonorNotificationTask implements Runnable {
    private final Object lock;
    private final Donor[] donors;
    private final String taskLabel;

    public DonorNotificationTask(Object lock, Donor[] donors, String taskLabel) {
        this.lock = lock;
        this.donors = donors;
        this.taskLabel = taskLabel;
    }

    @Override
    public void run() {
        synchronized (lock) {
            System.out.println("[Synchronized Block - " + Thread.currentThread().getName() + "] " + taskLabel);
            for (Donor d : donors) {
                if (d != null) {
                    System.out.println("   * Verified & Notified: " + d.getId() + " - " + d.getName());
                }
            }
        }
    }
}
