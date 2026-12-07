package com.blooddonor.model;

import com.blooddonor.exceptions.InvalidAgeException;
import com.blooddonor.exceptions.InvalidBloodGroupException;

/**
 * Module 2 & 3: Abstract base class Person.
 * Demonstrates:
 * - Abstract Class & Abstract Methods (Module 3)
 * - Access Control: private, protected, package-private (default), public (Module 2 & 4)
 * - static keyword, final keyword, this keyword, constructors (Module 2)
 * - throws Custom Exceptions (Module 4)
 */
public abstract class Person {
    // Module 2: final constant & static counter
    public static final String COUNTRY = "India";
    private static int totalPersonsCreated = 0;

    // Module 2 & 4: All four access modifiers
    private String id;                 // private: accessible only via getter
    protected String bloodGroup;       // protected: accessible in subclasses & same package
    String city;                       // package-private (default): accessible in com.blooddonor.model
    public String name;                // public: accessible everywhere

    private int age;
    private String phone;

    // Module 2: Static initialization block
    static {
        totalPersonsCreated = 0;
    }

    // Default constructor
    public Person() {
        this.id = "P000";
        this.name = "Unknown";
        this.age = 18;
        this.phone = "0000000000";
        this.city = "Unknown";
        this.bloodGroup = "O+";
        totalPersonsCreated++;
    }

    // Parameterized constructor using 'this' keyword
    public Person(String id, String name, int age, String phone, String city, String bloodGroup)
            throws InvalidAgeException, InvalidBloodGroupException {
        this.id = id;
        this.name = name;
        setAge(age);
        setPhone(phone);
        this.city = city;
        setBloodGroup(bloodGroup);
        totalPersonsCreated++;
    }

    // Abstract methods (Module 3)
    public abstract String getRole();
    public abstract void displayDetails();

    // Regular method in abstract class (Module 3)
    public void printBasicInfo() {
        System.out.println("ID: " + id + " | Name: " + name + " | City: " + city + " | Country: " + COUNTRY);
    }

    // Static method (Module 2)
    public static int getTotalPersonsCreated() {
        return totalPersonsCreated;
    }

    // Encapsulated Getters & Setters with validation (Module 2 & 4)
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidAgeException {
        if (age < 1 || age > 120) {
            throw new InvalidAgeException("Age must be between 1 and 120. Entered: " + age);
        }
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().length() < 10) {
            throw new IllegalArgumentException("Phone number must have at least 10 digits.");
        }
        this.phone = phone.trim();
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) throws InvalidBloodGroupException {
        if (!isValidBloodGroupFormat(bloodGroup)) {
            throw new InvalidBloodGroupException("Invalid blood group: " + bloodGroup);
        }
        this.bloodGroup = bloodGroup.toUpperCase().trim();
    }

    public static boolean isValidBloodGroupFormat(String bg) {
        if (bg == null) return false;
        String clean = bg.toUpperCase().trim();
        String[] valid = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        // Module 1: For-Each loop
        for (String v : valid) {
            if (v.equals(clean)) {
                return true;
            }
        }
        return false;
    }
}
