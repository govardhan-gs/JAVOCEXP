package com.blooddonor.service;

import com.blooddonor.exceptions.DonorNotFoundException;
import com.blooddonor.exceptions.InvalidAgeException;
import com.blooddonor.exceptions.InvalidBloodGroupException;
import com.blooddonor.model.AvailabilityStatus;
import com.blooddonor.model.Donor;
import com.blooddonor.model.Recipient;
import com.blooddonor.model.VerifiedDonor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Module 1, 2, 4 & 5: Central BloodBank managing donors & recipients using Arrays.
 * Demonstrates:
 * - Arrays (Donor[], Recipient[]) with dynamic resizing (Module 1)
 * - Method Overloading (searchDonors) & Returning Objects (Module 2)
 * - Custom Exceptions & try-catch-finally (Module 4)
 * - Synchronized methods for thread-safe donor updates (Module 5)
 */
public class BloodBank {
    private static final String DATA_DIR = "data";
    private static final String DONORS_FILE = DATA_DIR + File.separator + "donors.csv";
    private static final String RECIPIENTS_FILE = DATA_DIR + File.separator + "recipients.csv";

    private Donor[] donors;
    private int donorCount;

    private Recipient[] recipients;
    private int recipientCount;

    private int donorCounter = 100;
    private int recipientCounter = 200;

    public BloodBank() {
        this.donors = new Donor[20];
        this.donorCount = 0;
        this.recipients = new Recipient[20];
        this.recipientCount = 0;

        ensureDataDir();
        if (!loadDonorsFromFile()) {
            loadSampleData();
            saveDonorsToFile();
        }
        loadRecipientsFromFile();
    }

    private void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void ensureDonorCapacity() {
        if (donorCount >= donors.length) {
            Donor[] bigger = new Donor[donors.length * 2];
            for (int i = 0; i < donorCount; i++) {
                bigger[i] = donors[i];
            }
            donors = bigger;
        }
    }

    private void ensureRecipientCapacity() {
        if (recipientCount >= recipients.length) {
            Recipient[] bigger = new Recipient[recipients.length * 2];
            for (int i = 0; i < recipientCount; i++) {
                bigger[i] = recipients[i];
            }
            recipients = bigger;
        }
    }

    private void loadSampleData() {
        try {
            // Includes VerifiedDonor to demonstrate Multilevel Inheritance (Person -> Donor -> VerifiedDonor)
            donors[donorCount++] = new VerifiedDonor("D101", "Aarav Sharma", 24, "9876543210", "Bengaluru", "O-", AvailabilityStatus.AVAILABLE, "2026-06-15", "VER-BLR-01", 6);
            donors[donorCount++] = new Donor("D102", "Priya Nair", 21, "9845012345", "Bengaluru", "A+", AvailabilityStatus.AVAILABLE, "2026-05-20");
            donors[donorCount++] = new Donor("D103", "Rohan Verma", 28, "9900112233", "Mysuru", "B+", AvailabilityStatus.AVAILABLE, "2026-07-01");
            donors[donorCount++] = new Donor("D104", "Sneha Reddy", 23, "9740055667", "Bengaluru", "O+", AvailabilityStatus.RECENTLY_DONATED, "2026-11-20");
            donors[donorCount++] = new VerifiedDonor("D105", "Karthik Rao", 30, "9880099887", "Hubballi", "AB+", AvailabilityStatus.AVAILABLE, "2026-04-10", "VER-HBL-02", 4);
            donors[donorCount++] = new Donor("D106", "Ananya Gupta", 26, "9611223344", "Bengaluru", "A-", AvailabilityStatus.AVAILABLE, "2026-03-18");
            donors[donorCount++] = new Donor("D107", "Vikram Singh", 35, "9123456789", "Mysuru", "O-", AvailabilityStatus.UNAVAILABLE, "2026-10-05");
            donors[donorCount++] = new Donor("D108", "Meera Iyer", 22, "9988776655", "Bengaluru", "B-", AvailabilityStatus.AVAILABLE, "2026-06-30");
            donorCounter = 108;
        } catch (InvalidAgeException | InvalidBloodGroupException e) {
            System.err.println("[WARN] Sample data error: " + e.getMessage());
        }
    }

    private boolean loadDonorsFromFile() {
        File file = new File(DONORS_FILE);
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;

                ensureDonorCapacity();
                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String phone = parts[3].trim();
                String city = parts[4].trim();
                String bloodGroup = parts[5].trim();
                AvailabilityStatus status = AvailabilityStatus.valueOf(parts[6].trim());
                String lastDonated = parts[7].trim();

                if (parts.length >= 10 && !parts[8].trim().isEmpty()) {
                    String verId = parts[8].trim();
                    int totalDonations = Integer.parseInt(parts[9].trim());
                    donors[donorCount++] = new VerifiedDonor(id, name, age, phone, city, bloodGroup, status, lastDonated, verId, totalDonations);
                } else {
                    donors[donorCount++] = new Donor(id, name, age, phone, city, bloodGroup, status, lastDonated);
                }
                updateDonorCounter(id);
            }
            return true;
        } catch (IOException | NumberFormatException | InvalidAgeException | InvalidBloodGroupException e) {
            System.err.println("[WARN] Could not load donors.csv: " + e.getMessage());
            return false;
        }
    }

    private void saveDonorsToFile() {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DONORS_FILE))) {
            writer.write("id,name,age,phone,city,bloodGroup,status,lastDonatedDate,verificationId,totalDonations");
            writer.newLine();
            for (int i = 0; i < donorCount; i++) {
                Donor d = donors[i];
                String verId = "";
                String totalDon = "";
                if (d instanceof VerifiedDonor) {
                    VerifiedDonor vd = (VerifiedDonor) d;
                    verId = vd.getVerificationId();
                    totalDon = String.valueOf(vd.getTotalDonations());
                }
                writer.write(String.join(",",
                        safeCsv(d.getId()),
                        safeCsv(d.getName()),
                        String.valueOf(d.getAge()),
                        safeCsv(d.getPhone()),
                        safeCsv(d.getCity()),
                        safeCsv(d.getBloodGroup()),
                        d.getStatus().name(),
                        safeCsv(d.getLastDonatedDate()),
                        safeCsv(verId),
                        totalDon
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not save donors.csv: " + e.getMessage());
        }
    }

    private void loadRecipientsFromFile() {
        File file = new File(RECIPIENTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;

                ensureRecipientCapacity();
                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String phone = parts[3].trim();
                String city = parts[4].trim();
                String bloodGroup = parts[5].trim();
                String hospital = parts[6].trim();
                String urgency = parts[7].trim();

                recipients[recipientCount++] = new Recipient(id, name, age, phone, city, bloodGroup, hospital, urgency);
                updateRecipientCounter(id);
            }
        } catch (IOException | NumberFormatException | InvalidAgeException | InvalidBloodGroupException e) {
            System.err.println("[WARN] Could not load recipients.csv: " + e.getMessage());
        }
    }

    private void saveRecipientsToFile() {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RECIPIENTS_FILE))) {
            writer.write("id,name,age,phone,city,bloodGroup,hospitalName,urgencyLevel");
            writer.newLine();
            for (int i = 0; i < recipientCount; i++) {
                Recipient r = recipients[i];
                writer.write(String.join(",",
                        safeCsv(r.getId()),
                        safeCsv(r.getName()),
                        String.valueOf(r.getAge()),
                        safeCsv(r.getPhone()),
                        safeCsv(r.getCity()),
                        safeCsv(r.getBloodGroup()),
                        safeCsv(r.getHospitalName()),
                        safeCsv(r.getUrgencyLevel())
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not save recipients.csv: " + e.getMessage());
        }
    }

    private void updateDonorCounter(String id) {
        if (id.startsWith("D")) {
            try {
                int num = Integer.parseInt(id.substring(1));
                if (num > donorCounter) donorCounter = num;
            } catch (NumberFormatException ignored) {}
        }
    }

    private void updateRecipientCounter(String id) {
        if (id.startsWith("R")) {
            try {
                int num = Integer.parseInt(id.substring(1));
                if (num > recipientCounter) recipientCounter = num;
            } catch (NumberFormatException ignored) {}
        }
    }

    private String safeCsv(String value) {
        if (value == null) return "";
        return value.replace(",", ";").trim();
    }

    // Module 5: synchronized method for thread-safe donor registration
    public synchronized Donor addDonor(String name, int age, String phone, String city, String bloodGroup,
                                       AvailabilityStatus status, String lastDonatedDate)
            throws InvalidAgeException, InvalidBloodGroupException {
        ensureDonorCapacity();
        String id = "D" + (++donorCounter);
        Donor donor = new Donor(id, name, age, phone, city, bloodGroup, status, lastDonatedDate);
        donors[donorCount++] = donor;
        saveDonorsToFile();
        return donor;
    }

    public synchronized Recipient addRecipient(String name, int age, String phone, String city, String bloodGroup,
                                               String hospitalName, String urgencyLevel)
            throws InvalidAgeException, InvalidBloodGroupException {
        ensureRecipientCapacity();
        String id = "R" + (++recipientCounter);
        Recipient recipient = new Recipient(id, name, age, phone, city, bloodGroup, hospitalName, urgencyLevel);
        recipients[recipientCount++] = recipient;
        saveRecipientsToFile();
        return recipient;
    }

    public Donor[] getAllDonors() {
        Donor[] copy = new Donor[donorCount];
        for (int i = 0; i < donorCount; i++) {
            copy[i] = donors[i];
        }
        return copy;
    }

    public int getDonorCount() {
        return donorCount;
    }

    // Module 2 & 4: Returning object + throwing custom unchecked exception
    public Donor findDonorById(String id) {
        for (int i = 0; i < donorCount; i++) {
            if (donors[i].getId().equalsIgnoreCase(id.trim())) {
                return donors[i];
            }
        }
        throw new DonorNotFoundException("Donor with ID '" + id + "' was not found.");
    }

    // Module 5: synchronized method for thread-safe status update
    public synchronized boolean updateDonorStatus(String donorId, AvailabilityStatus newStatus) {
        Donor donor = findDonorById(donorId);
        donor.setStatus(newStatus);
        saveDonorsToFile();
        return true;
    }

    // Module 2: Method Overloading #1
    public Donor[] searchDonors(String requiredBloodGroup, SearchStrategy strategy) {
        Donor[] matches = strategy.search(donors, donorCount, requiredBloodGroup);
        strategy.logSearchSummary(requiredBloodGroup, matches.length);
        return matches;
    }

    // Module 2: Method Overloading #2 (filter by city)
    public Donor[] searchDonors(String requiredBloodGroup, String city, SearchStrategy strategy) {
        Donor[] allMatches = strategy.search(donors, donorCount, requiredBloodGroup);
        Donor[] temp = new Donor[allMatches.length];
        int count = 0;
        for (Donor d : allMatches) {
            if (d.getCity().equalsIgnoreCase(city.trim())) {
                temp[count++] = d;
            }
        }
        Donor[] cityMatches = new Donor[count];
        for (int i = 0; i < count; i++) {
            cityMatches[i] = temp[i];
        }
        strategy.logSearchSummary(requiredBloodGroup + " (" + city + ")", cityMatches.length);
        return cityMatches;
    }
}
