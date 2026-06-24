package com.firstbank.model;

import java.time.LocalDate;

/** Fixed Deposit account: minimum 1,000,000 UGX, locked term, highest interest. */
public class FixedDepositAccount extends Account {

    public FixedDepositAccount(String firstName, String lastName, String nin, String email,
                                String phoneNumber, String pin, LocalDate dateOfBirth,
                                String branch, double openingDeposit) {
        super(firstName, lastName, nin, email, phoneNumber, pin, dateOfBirth, branch, openingDeposit);
    }

    @Override
    public double minimumDeposit() {
        return 1_000_000;
    }

    @Override
    public String accountTypeName() {
        return "Fixed Deposit";
    }

    @Override
    public String specialRule() {
        return "Locked term, highest interest";
    }
}
