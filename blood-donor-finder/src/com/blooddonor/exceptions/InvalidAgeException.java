package com.blooddonor.exceptions;

/**
 * Module 4: Custom Checked Exception Subclass.
 * Thrown when a donor's or recipient's age is outside the valid range.
 */
public class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}
