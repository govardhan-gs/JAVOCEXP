package com.blooddonor.exceptions;

/**
 * Module 4: Custom Unchecked Exception Subclass.
 * Thrown when a donor ID lookup fails.
 */
public class DonorNotFoundException extends RuntimeException {
    public DonorNotFoundException(String message) {
        super(message);
    }
}
