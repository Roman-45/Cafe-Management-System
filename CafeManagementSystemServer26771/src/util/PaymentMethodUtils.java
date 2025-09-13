package util;

import java.util.*;

/**
 * Utility class for handling payment methods without using enums
 * Use this if you prefer to keep PaymentMethod as String
 * Compatible with Java 7+
 */
public class PaymentMethodUtils {
    
    // Define valid payment methods as constants
    public static final String CASH = "CASH";
    public static final String CREDIT_CARD = "CREDIT_CARD";
    public static final String DEBIT_CARD = "DEBIT_CARD";
    public static final String MOBILE_MONEY = "MOBILE_MONEY";
    public static final String BANK_TRANSFER = "BANK_TRANSFER";
    public static final String DIGITAL_WALLET = "DIGITAL_WALLET";
    
    // Set of valid payment methods - initialized in static block for Java 7 compatibility
    private static final Set<String> VALID_PAYMENT_METHODS;
    
    // Map for display names - initialized in static block for Java 7 compatibility
    private static final Map<String, String> DISPLAY_NAMES;
    
    static {
        // Initialize valid payment methods
        VALID_PAYMENT_METHODS = new HashSet<>();
        VALID_PAYMENT_METHODS.add(CASH);
        VALID_PAYMENT_METHODS.add(CREDIT_CARD);
        VALID_PAYMENT_METHODS.add(DEBIT_CARD);
        VALID_PAYMENT_METHODS.add(MOBILE_MONEY);
        VALID_PAYMENT_METHODS.add(BANK_TRANSFER);
        VALID_PAYMENT_METHODS.add(DIGITAL_WALLET);
        
        // Initialize display names
        DISPLAY_NAMES = new HashMap<>();
        DISPLAY_NAMES.put(CASH, "Cash");
        DISPLAY_NAMES.put(CREDIT_CARD, "Credit Card");
        DISPLAY_NAMES.put(DEBIT_CARD, "Debit Card");
        DISPLAY_NAMES.put(MOBILE_MONEY, "Mobile Money");
        DISPLAY_NAMES.put(BANK_TRANSFER, "Bank Transfer");
        DISPLAY_NAMES.put(DIGITAL_WALLET, "Digital Wallet");
    }
    
    /**
     * Validate if a payment method is valid
     */
    public static boolean isValid(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            return false;
        }
        return VALID_PAYMENT_METHODS.contains(paymentMethod.toUpperCase().trim());
    }
    
    /**
     * Normalize payment method string
     */
    public static String normalize(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            return CASH;
        }
        
        String normalized = paymentMethod.toUpperCase().trim();
        return VALID_PAYMENT_METHODS.contains(normalized) ? normalized : CASH;
    }
    
    /**
     * Get display name for payment method
     */
    public static String getDisplayName(String paymentMethod) {
        if (paymentMethod == null) {
            return DISPLAY_NAMES.get(CASH);
        }
        String key = paymentMethod.toUpperCase().trim();
        return DISPLAY_NAMES.containsKey(key) ? DISPLAY_NAMES.get(key) : paymentMethod;
    }
    
    /**
     * Get all valid payment methods
     */
    public static Set<String> getAllPaymentMethods() {
        return new HashSet<>(VALID_PAYMENT_METHODS);
    }
    
    /**
     * Get payment method from display name
     */
    public static String fromDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return CASH;
        }
        
        for (Map.Entry<String, String> entry : DISPLAY_NAMES.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(displayName.trim())) {
                return entry.getKey();
            }
        }
        
        return normalize(displayName); // Try to normalize it
    }
    
    /**
     * Get default payment method
     */
    public static String getDefault() {
        return CASH;
    }
    
    /**
     * Check if payment method requires additional verification
     */
    public static boolean requiresVerification(String paymentMethod) {
        String normalized = normalize(paymentMethod);
        return CREDIT_CARD.equals(normalized) || 
               DEBIT_CARD.equals(normalized) || 
               MOBILE_MONEY.equals(normalized);
    }
    
    /**
     * Check if payment method is electronic
     */
    public static boolean isElectronic(String paymentMethod) {
        String normalized = normalize(paymentMethod);
        return !CASH.equals(normalized);
    }
    
    /**
     * Get a list of all payment methods for dropdown/selection
     */
    public static List<String> getPaymentMethodList() {
        List<String> methods = new ArrayList<>();
        methods.add(CASH);
        methods.add(CREDIT_CARD);
        methods.add(DEBIT_CARD);
        methods.add(MOBILE_MONEY);
        methods.add(BANK_TRANSFER);
        methods.add(DIGITAL_WALLET);
        return methods;
    }
    
    /**
     * Get a list of payment method display names for UI
     */
    public static List<String> getPaymentMethodDisplayList() {
        List<String> displayMethods = new ArrayList<>();
        displayMethods.add("Cash");
        displayMethods.add("Credit Card");
        displayMethods.add("Debit Card");
        displayMethods.add("Mobile Money");
        displayMethods.add("Bank Transfer");
        displayMethods.add("Digital Wallet");
        return displayMethods;
    }
}