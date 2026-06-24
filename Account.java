package com.firstbank.model;

import java.time.LocalDate;

/**
 * Abstract base class for all First Bank Uganda account types.
 *
 * This is the heart of the OOP design required by the coursework:
 * - Holds all the state common to every account (client details, DOB, etc.)
 * - Declares abstract methods that each concrete subclass MUST implement
 *   differently (minimumDeposit, specialRule, accountTypeName)
 * - The form code never asks "if accountType == SAVINGS"; instead it calls
 *   account.minimumDeposit() on whatever subtype the client picked. This is
 *   polymorphism: the same method call produces different behaviour
 *   depending on the real (runtime) object type.
 */
public abstract class Account {

    protected String firstName;
    protected String lastName;
    protected String nin;
    protected String email;
    protected String phoneNumber;
    protected String pin;
    protected LocalDate dateOfBirth;
    protected String branch;
    protected double openingDeposit;
    protected String accountNumber; // assigned only after a successful submit

    public Account(String firstName, String lastName, String nin, String email,
                    String phoneNumber, String pin, LocalDate dateOfBirth,
                    String branch, double openingDeposit) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.nin = nin;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.pin = pin;
        this.dateOfBirth = dateOfBirth;
        this.branch = branch;
        this.openingDeposit = openingDeposit;
    }

    // ---- Abstract methods: every subclass MUST provide its own version ----

    /** The minimum opening deposit (UGX) required for this account type. */
    public abstract double minimumDeposit();

    /** Short human-readable name, e.g. "Savings", "Fixed Deposit". */
    public abstract String accountTypeName();

    /** One-line description of the special rule for this account type. */
    public abstract String specialRule();

    /**
     * Hook for any extra, account-type-specific validation beyond the
     * generic rules (e.g. Student needs age 18-25, Joint needs a 2nd NIN).
     * Default implementation does nothing; subclasses override as needed.
     * Returns an error message, or null if no extra problem was found.
     */
    public String extraValidation(int ageYears) {
        return null;
    }

    /** Calculates age in whole years as of today, from the date of birth. */
    public int calculateAge() {
        return java.time.Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /**
     * Checks the deposit the client entered against this account's minimum.
     * This is the polymorphic validation step required by part (e) of the
     * brief: the form calls this same method regardless of which concrete
     * subclass was selected.
     */
    public boolean isDepositSufficient() {
        return openingDeposit >= minimumDeposit();
    }

    // ---- Getters / setters ----

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getNin() { return nin; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPin() { return pin; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getBranch() { return branch; }
    public double getOpeningDeposit() { return openingDeposit; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Builds the formatted summary line shown in the read-only "Account
     * Summary" area, matching the example format given in the brief:
     * ACC: KLA-2026-000142 | Okello Allan | Savings | Kampala | DOB 2004-02-29 |
     * +256772123456 | Deposit 50,000 | okello.allan@firstbank.co.ug
     */
    public String toSummaryString() {
        java.text.NumberFormat nf = java.text.NumberFormat.getIntegerInstance();
        return String.format("ACC: %s | %s | %s | %s | DOB %s | %s | Deposit %s | %s",
                accountNumber,
                getFullName(),
                accountTypeName(),
                branch,
                dateOfBirth.toString(),
                phoneNumber,
                nf.format((long) openingDeposit),
                email);
    }
}
