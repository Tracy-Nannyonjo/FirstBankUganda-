package com.firstbank.model;

import java.time.LocalDate;

/** Current account: minimum 200,000 UGX, overdraft allowed, no interest. */
public class CurrentAccount extends Account {

    public CurrentAccount(String firstName, String lastName, String nin, String email,
                           String phoneNumber, String pin, LocalDate dateOfBirth,
                           String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, pin, dateOfBirth, branch, openingDeposit);
    }

    @Override
    public double minimumDeposit() {
        return 200_000;
    }

    @Override
    public String accountTypeName() {
        return "Current";
    }

    @Override
    public String specialRule() {
        return "Overdraft allowed, no interest";
    }
}
