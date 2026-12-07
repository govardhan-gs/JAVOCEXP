package com.blooddonor.model;

import com.blooddonor.exceptions.InvalidAgeException;
import com.blooddonor.exceptions.InvalidBloodGroupException;

/**
 * Module 3: Recipient class extending Person (Hierarchical Inheritance + Method Overriding).
 */
public class Recipient extends Person {
    private String hospitalName;
    private String urgencyLevel;

    public Recipient(String id, String name, int age, String phone, String city, String bloodGroup,
                     String hospitalName, String urgencyLevel)
            throws InvalidAgeException, InvalidBloodGroupException {
        super(id, name, age, phone, city, bloodGroup);
        this.hospitalName = hospitalName;
        this.urgencyLevel = urgencyLevel;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(String urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }

    @Override
    public String getRole() {
        return "Blood Recipient";
    }

    @Override
    public void displayDetails() {
        System.out.printf("Recipient [%s] %s (Age: %d, Blood Needed: %s, Hospital: %s, City: %s, Urgency: %s, Phone: %s)%n",
                getId(), getName(), getAge(), getBloodGroup(), hospitalName, getCity(), urgencyLevel, getPhone());
    }
}
