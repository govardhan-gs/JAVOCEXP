package com.blooddonor.exceptions;

/**
 * Module 4: Custom Checked Exception Subclass.
 * Thrown when an unrecognized blood group is entered.
 */
public class InvalidBloodGroupException extends Exception {
    public InvalidBloodGroupException(String message) {
        super(message);
    }
}
