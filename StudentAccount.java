package com.firstbank.model;

import java.time.LocalDate;

/**
 * Student account: minimum 10,000 UGX. Extra rule: applicant age must be
 * 18-25 inclusive (stricter than the generic 18-75 rule applied to everyone
 * else). This class overrides extraValidation() to enforce that.
 */
public class StudentAccount extends Account {

    public StudentAccount(String firstName, String lastName, String nin, String email,
                           String phoneNumber, String pin, LocalDate dateOfBirth,
                           String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, pin, dateOfBirth, branch, openingDeposit);
    }

    @Override
    public double minimumDeposit() {
        return 10_000;
    }

    @Override
    public String accountTypeName() {
        return "Student";
    }

    @Override
    public String specialRule() {
        return "Applicant age must be 18-25";
    }

    @Override
    public String extraValidation(int ageYears) {
        if (ageYears < 18 || ageYears > 25) {
            return "Student accounts require the applicant's age to be between 18 and 25 (current age: " + ageYears + ").";
        }
        return null;
    }
}
