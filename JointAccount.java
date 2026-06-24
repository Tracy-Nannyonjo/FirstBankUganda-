package com.firstbank.model;

import java.time.LocalDate;

/**
 * Joint account: minimum 100,000 UGX. Extra rule: requires a second NIN
 * (the co-applicant's National ID). This class adds a field that only it
 * has (secondNin) and overrides extraValidation() to check it's present
 * and well-formed (same 14-character alphanumeric rule as the primary NIN).
 */
public class JointAccount extends Account {

    private String secondNin;

    public JointAccount(String firstName, String lastName, String nin, String email,
                         String phoneNumber, String pin, LocalDate dateOfBirth,
                         String branch, double openingDeposit, String secondNin) {
        super(firstName, lastName, nin, email, phoneNumber, pin, dateOfBirth, branch, openingDeposit);
        this.secondNin = secondNin;
    }

    public String getSecondNin() {
        return secondNin;
    }

    @Override
    public double minimumDeposit() {
        return 100_000;
    }

    @Override
    public String accountTypeName() {
        return "Joint";
    }

    @Override
    public String specialRule() {
        return "Requires a second NIN";
    }

    @Override
    public String extraValidation(int ageYears) {
        if (secondNin == null || !secondNin.trim().matches("^[A-Z0-9]{14}$")) {
            return "Joint accounts require a valid second NIN (14 uppercase alphanumeric characters).";
        }
        if (secondNin.trim().equalsIgnoreCase(nin.trim())) {
            return "The second NIN must be different from the applicant's own NIN.";
        }
        return null;
    }
}
