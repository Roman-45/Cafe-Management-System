package model;

import java.util.*;

/**
 * Enum for payment methods in the Coffee Management System
 * Compatible with Java 7+
 */
public enum PaymentMethod {
    CASH("Cash"),
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    MOBILE_MONEY("Mobile Money"),
    BANK_TRANSFER("Bank Transfer"),
    DIGITAL_WALLET("Digital Wallet");
    
    private final String displayName;
    
    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return this.name(); // Returns the enum constant name (e.g., "CASH")
    }
    
    /**
     * Get PaymentMethod from string, with fallback to CASH
     * Compatible with older Java versions
     */
    public static PaymentMethod fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return CASH;
        }
        
        try {
            return PaymentMethod.valueOf(value.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            // Try to match by display name
            for (PaymentMethod method : PaymentMethod.values()) {
                if (method.getDisplayName().equalsIgnoreCase(value)) {
                    return method;
                }
            }
            return CASH; // Default fallback
        }
    }
    
    /**
     * Check if a string represents a valid payment method
     */
    public static boolean isValid(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        try {
            PaymentMethod.valueOf(value.toUpperCase().replace(" ", "_"));
            return true;
        } catch (IllegalArgumentException e) {
            // Check display names too
            for (PaymentMethod method : PaymentMethod.values()) {
                if (method.getDisplayName().equalsIgnoreCase(value)) {
                    return true;
                }
            }
            return false;
        }
    }
    
    /**
     * Get all payment method values as strings
     */
    public static List<String> getAllAsStrings() {
        List<String> methods = new ArrayList<>();
        for (PaymentMethod method : PaymentMethod.values()) {
            methods.add(method.name());
        }
        return methods;
    }
    
    /**
     * Get all display names
     */
    public static List<String> getAllDisplayNames() {
        List<String> displayNames = new ArrayList<>();
        for (PaymentMethod method : PaymentMethod.values()) {
            displayNames.add(method.getDisplayName());
        }
        return displayNames;
    }
}