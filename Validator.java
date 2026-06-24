package com.firstbank.util;

import java.util.regex.Pattern;

/**
 * Central place for every validation rule listed in part (c) of the
 * coursework brief. Keeping these as small static methods (rather than
 * scattering checks across the GUI code) makes the form class easier to
 * read and lets every rule be tested independently.
 *
 * Every method returns null when the value is VALID, or a short error
 * message string when it is INVALID. The form collects all non-null
 * messages and shows them as inline errors + a summary dialog.
 */
public final class Validator {

    private Validator() { } // utility class, never instantiated

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]{2,30}$");
    private static final Pattern NIN_PATTERN = Pattern.compile("^[A-Z0-9]{14}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+256\\d{9}$");
    private static final Pattern PIN_PATTERN = Pattern.compile("^\\d{4,6}$");

    public static String validateName(String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            return label + " is required.";
        }
        String trimmed = value.trim();
        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            return label + " must be letters only, 2-30 characters.";
        }
        return null;
    }

    public static String validateNin(String nin) {
        if (nin == null || nin.trim().isEmpty()) {
            return "National ID (NIN) is required.";
        }
        String trimmed = nin.trim();
        if (!NIN_PATTERN.matcher(trimmed).matches()) {
            return "National ID (NIN) must be exactly 14 uppercase alphanumeric characters.";
        }
        return null;
    }

    public static String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required.";
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Email must be a valid email address.";
        }
        return null;
    }

    public static String validateEmailMatch(String email, String confirmEmail) {
        if (confirmEmail == null || confirmEmail.trim().isEmpty()) {
            return "Confirm Email is required.";
        }
        if (email != null && !email.trim().equalsIgnoreCase(confirmEmail.trim())) {
            return "Email and Confirm Email must match.";
        }
        return null;
    }

    public static String validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone Number is required.";
        }
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            return "Phone Number must follow the Ugandan format +256XXXXXXXXX (12 digits after +256).";
        }
        return null;
    }

    public static String validatePin(String label, String pin) {
        if (pin == null || pin.trim().isEmpty()) {
            return label + " is required.";
        }
        String trimmed = pin.trim();
        if (!PIN_PATTERN.matcher(trimmed).matches()) {
            return label + " must be numeric, 4-6 digits.";
        }
        if (trimmed.chars().distinct().count() == 1) {
            return label + " must not be all-identical digits (e.g. 0000).";
        }
        return null;
    }

    public static String validatePinMatch(String pin, String confirmPin) {
        if (confirmPin == null || confirmPin.trim().isEmpty()) {
            return "Confirm PIN is required.";
        }
        if (pin != null && !pin.trim().equals(confirmPin.trim())) {
            return "PIN and Confirm PIN must match.";
        }
        return null;
    }

    public static String validateAge(int age, boolean isStudent) {
        if (age < 18 || age > 75) {
            return "Age must be between 18 and 75 inclusive (current age: " + age + ").";
        }
        if (isStudent && (age < 18 || age > 25)) {
            return "Student accounts require age 18-25 (current age: " + age + ").";
        }
        return null;
    }

    public static String validateDeposit(String depositText, double minimum, String accountType) {
        if (depositText == null || depositText.trim().isEmpty()) {
            return "Opening Deposit is required.";
        }
        double value;
        try {
            value = Double.parseDouble(depositText.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return "Opening Deposit must be a number.";
        }
        if (value < 0) {
            return "Opening Deposit cannot be negative.";
        }
        if (value < minimum) {
            java.text.NumberFormat nf = java.text.NumberFormat.getIntegerInstance();
            return "Opening Deposit for " + accountType + " must be at least UGX " + nf.format((long) minimum) + ".";
        }
        return null;
    }

    /** Returns true if the given year is a leap year (used for DOB day combo). */
    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    /** Number of days in a given month/year, accounting for leap years. */
    public static int daysInMonth(int month, int year) {
        switch (month) {
            case 1: case 3: case 5: case 7: case 8: case 10: case 12:
                return 31;
            case 4: case 6: case 9: case 11:
                return 30;
            case 2:
                return isLeapYear(year) ? 29 : 28;
            default:
                return 31;
        }
    }
}
