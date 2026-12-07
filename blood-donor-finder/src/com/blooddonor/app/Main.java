package com.blooddonor.app;

import com.blooddonor.exceptions.DonorNotFoundException;
import com.blooddonor.exceptions.InvalidAgeException;
import com.blooddonor.exceptions.InvalidBloodGroupException;
import com.blooddonor.model.AvailabilityStatus;
import com.blooddonor.model.Donor;
import com.blooddonor.model.Person;
import com.blooddonor.model.Recipient;
import com.blooddonor.model.VerifiedDonor;
import com.blooddonor.service.BloodBank;
import com.blooddonor.service.BloodCompatibilityChecker;
import com.blooddonor.service.CompatiblePrioritySearch;
import com.blooddonor.service.ExactMatchSearch;
import com.blooddonor.service.SearchStrategy;
import com.blooddonor.threads.DonorNotificationTask;
import com.blooddonor.threads.EmergencyAlertThread;

import java.util.Scanner;

/**
 * Module 1-5 Complete Console Application: Emergency Blood Donor Finder and Management System.
 * Run with: java -cp out com.blooddonor.app.Main
 */
public class Main {
    private static final BloodBank bloodBank = new BloodBank();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("     EMERGENCY BLOOD DONOR FINDER AND MANAGEMENT SYSTEM (JAVA)    ");
        System.out.println("==================================================================");
        System.out.println("Main Thread: " + Thread.currentThread().getName()
                + " | Priority: " + Thread.currentThread().getPriority());

        String input;
        // Module 1: do-while loop for menu
        do {
            printMenu();
            System.out.print("Enter your choice (1-7): ");
            input = scanner.nextLine().trim();

            // Module 1: Traditional switch statement
            switch (input) {
                case "1":
                    registerDonor();
                    break;
                case "2":
                    searchDonorsMenu();
                    break;
                case "3":
                    updateDonorStatusMenu();
                    break;
                case "4":
                    viewAllDonors();
                    break;
                case "5":
                    registerRecipientAndMatch();
                    break;
                case "6":
                    demonstrateOopAndMultilevel();
                    break;
                case "7":
                    System.out.println("\nThank you for using Emergency Blood Donor Finder. Stay safe!");
                    break;
                default:
                    System.out.println("\n[!] Invalid choice. Please enter a number from 1 to 7.");
                    continue;
            }
        } while (!input.equals("7"));

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n------------------------- MAIN MENU -------------------------");
        System.out.println("1. Register New Blood Donor");
        System.out.println("2. Search Compatible Blood Donors");
        System.out.println("3. Update Donor Availability Status");
        System.out.println("4. View All Registered Donors");
        System.out.println("5. Register Recipient Emergency Request & Dispatch Alert Threads");
        System.out.println("6. OOP Demo: Inheritance, Polymorphism & Multilevel Hierarchy");
        System.out.println("7. Exit");
        System.out.println("-------------------------------------------------------------");
    }

    private static void registerDonor() {
        System.out.println("\n--- Register New Blood Donor ---");
        // Module 4: try-catch with multiple catch clauses & finally
        try {
            System.out.print("Full Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Age (18-65): ");
            int age = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Phone Number (10 digits): ");
            String phone = scanner.nextLine().trim();

            System.out.print("City: ");
            String city = scanner.nextLine().trim();

            System.out.print("Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-): ");
            String bloodGroup = scanner.nextLine().trim().toUpperCase();

            System.out.print("Last Donated Date (e.g., 2026-08-10 or None): ");
            String lastDonated = scanner.nextLine().trim();

            Donor donor = bloodBank.addDonor(
                    name, age, phone, city, bloodGroup, AvailabilityStatus.AVAILABLE, lastDonated
            );
            System.out.println("\n[SUCCESS] Donor registered! Assigned ID: " + donor.getId());
        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Age must be a valid integer.");
        } catch (InvalidAgeException | InvalidBloodGroupException e) {
            System.out.println("\n[CUSTOM EXCEPTION] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        } finally {
            System.out.println("[Info] Returned to Main Menu.");
        }
    }

    private static void searchDonorsMenu() {
        System.out.println("\n--- Search Blood Donors ---");
        System.out.print("Required Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-): ");
        String bloodGroup = scanner.nextLine().trim().toUpperCase();

        // Module 3: Static method in an interface
        if (!SearchStrategy.isQueryValid(bloodGroup)) {
            System.out.println("[ERROR] Invalid blood group entered.");
            return;
        }

        System.out.println("Select Search Strategy (Interface Polymorphism):");
        System.out.println("  1. Compatible Priority Search (Exact match first, then O- / compatible)");
        System.out.println("  2. Exact Blood Group Match Only");
        System.out.print("Choice (1 or 2): ");
        String strategyChoice = scanner.nextLine().trim();

        SearchStrategy strategy = strategyChoice.equals("2")
                ? new ExactMatchSearch()
                : new CompatiblePrioritySearch();

        System.out.print("Filter by City? (Press Enter for all cities, or type city name): ");
        String city = scanner.nextLine().trim();

        // Module 2: Overloaded searchDonors methods
        Donor[] results = city.isEmpty()
                ? bloodBank.searchDonors(bloodGroup, strategy)
                : bloodBank.searchDonors(bloodGroup, city, strategy);

        int pct = BloodCompatibilityChecker.calculateMatchPercentage(results.length, bloodBank.getDonorCount());
        System.out.println("Match Coverage: " + pct + "% of total registered donors.");

        if (results.length == 0) {
            System.out.println("[!] No available matching donors found.");
        } else {
            printDonorTableHeader();
            for (Donor d : results) {
                d.displayDetails();
            }
            printDonorTableFooter();
        }
    }

    private static void updateDonorStatusMenu() {
        System.out.println("\n--- Update Donor Availability Status ---");
        System.out.print("Enter Donor ID (e.g., D101): ");
        String id = scanner.nextLine().trim();

        // Module 4: Nested try statement
        try {
            Donor donor = bloodBank.findDonorById(id);
            System.out.println("Current Status for " + donor.getName() + ": " + donor.getStatus().getLabel());
            System.out.println("Select New Status: 1. Available  2. Recently Donated  3. Unavailable");
            System.out.print("Choice (1-3): ");

            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                AvailabilityStatus newStatus;
                switch (choice) {
                    case 1: newStatus = AvailabilityStatus.AVAILABLE; break;
                    case 2: newStatus = AvailabilityStatus.RECENTLY_DONATED; break;
                    case 3: newStatus = AvailabilityStatus.UNAVAILABLE; break;
                    default:
                        System.out.println("[ERROR] Invalid status choice.");
                        return;
                }
                bloodBank.updateDonorStatus(id, newStatus);
                System.out.println("[SUCCESS] Updated status for " + donor.getName() + " to: " + newStatus.getLabel());
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Please enter a numeric choice (1, 2, or 3).");
            }
        } catch (DonorNotFoundException e) {
            System.out.println("[CUSTOM EXCEPTION] " + e.getMessage());
        }
    }

    private static void viewAllDonors() {
        Donor[] all = bloodBank.getAllDonors();
        System.out.println("\n--- All Registered Donors (" + all.length + ") ---");
        printDonorTableHeader();
        for (Donor d : all) {
            d.displayDetails();
        }
        printDonorTableFooter();
    }

    private static void registerRecipientAndMatch() {
        System.out.println("\n--- Emergency Recipient Request ---");
        try {
            System.out.print("Patient Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Patient Age: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Contact Phone (10 digits): ");
            String phone = scanner.nextLine().trim();
            System.out.print("City: ");
            String city = scanner.nextLine().trim();
            System.out.print("Required Blood Group: ");
            String bloodGroup = scanner.nextLine().trim().toUpperCase();
            System.out.print("Hospital Name: ");
            String hospital = scanner.nextLine().trim();
            System.out.print("Urgency Level (Critical / High / Normal): ");
            String urgency = scanner.nextLine().trim();

            Recipient recipient = bloodBank.addRecipient(name, age, phone, city, bloodGroup, hospital, urgency);
            System.out.println("\n[REGISTERED]");
            recipient.displayDetails();

            Donor[] matches = bloodBank.searchDonors(bloodGroup, new CompatiblePrioritySearch());
            if (matches.length == 0) {
                System.out.println("[!] No available compatible donors found right now.");
                return;
            }

            printDonorTableHeader();
            for (Donor d : matches) {
                d.displayDetails();
            }
            printDonorTableFooter();

            // Module 5: Multithreading with Thread, Runnable, Priority, isAlive(), join(), synchronized
            System.out.println("\n--- Dispatching Multithreaded Emergency Alerts (Module 5) ---");
            EmergencyAlertThread alertThread = new EmergencyAlertThread("Emergency-SMS-Thread", matches, hospital);
            alertThread.setPriority(8); // Module 5: Setting thread priority

            Object sharedLock = new Object();
            Thread logThread1 = new Thread(new DonorNotificationTask(sharedLock, matches, "Hospital Desk Log"), "Logger-1");
            Thread logThread2 = new Thread(new DonorNotificationTask(sharedLock, matches, "Blood Bank Audit Log"), "Logger-2");

            alertThread.start();
            System.out.println("Is alertThread alive? " + alertThread.isAlive());
            logThread1.start();
            logThread2.start();

            try {
                alertThread.join();
                logThread1.join();
                logThread2.join();
            } catch (InterruptedException e) {
                System.out.println("Main thread interrupted while waiting for alert threads.");
            }
            System.out.println("Is alertThread alive after join()? " + alertThread.isAlive());

        } catch (NumberFormatException e) {
            System.out.println("\n[ERROR] Age must be a valid number.");
        } catch (InvalidAgeException | InvalidBloodGroupException | IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private static void demonstrateOopAndMultilevel() {
        System.out.println("\n--- OOP Demo: Abstraction, Polymorphism & Multilevel Inheritance ---");
        try {
            Donor[] all = bloodBank.getAllDonors();
            Person p1 = all[0]; // VerifiedDonor (Person -> Donor -> VerifiedDonor)
            Person p2 = all[1]; // Donor (Person -> Donor)
            Person p3 = new Recipient("R999", "Arjun Mehta", 42, "9876500001", "Bengaluru", "A+", "Manipal Hospital", "Critical");

            Person[] people = { p1, p2, p3 };
            for (Person p : people) {
                System.out.println("Role (via Person reference): " + p.getRole());
                p.printBasicInfo();
                p.displayDetails();
                if (p instanceof VerifiedDonor) {
                    System.out.println("Multilevel Inheritance Verified Badge: " + ((VerifiedDonor) p).getBadge());
                }
                System.out.println();
            }
            System.out.println("Total Person objects created (static counter): " + Person.getTotalPersonsCreated());
        } catch (InvalidAgeException | InvalidBloodGroupException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static void printDonorTableHeader() {
        System.out.println("+--------+--------------------+-----+------+--------------+--------------+------------------+");
        System.out.println("| ID     | Name               | Age | Grp  | City         | Phone        | Status           |");
        System.out.println("+--------+--------------------+-----+------+--------------+--------------+------------------+");
    }

    private static void printDonorTableFooter() {
        System.out.println("+--------+--------------------+-----+------+--------------+--------------+------------------+");
    }
}
