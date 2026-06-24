package com.firstbank.model;

import java.time.LocalDate;

/** Savings account: minimum 50,000 UGX, earns interest, no overdraft. */
public class SavingsAccount extends Account {

    public SavingsAccount(String firstName, String lastName, String nin, String email,
                           String phoneNumber, String pin, LocalDate dateOfBirth,
                           String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, pin, dateOfBirth, branch, openingDeposit);
    }

    @Override
    public double minimumDeposit() {
        return 50_000;
    }

    @Override
    public String accountTypeName() {
        return "Savings";
    }

    @Override
    public String specialRule() {
        return "Earns interest, no overdraft";
    }
}
