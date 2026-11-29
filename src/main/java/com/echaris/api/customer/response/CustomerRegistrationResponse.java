package com.echaris.api.customer.response;

public record CustomerRegistrationResponse(
        CustomerResponse customer,
        String referralCode,
        boolean verificationRequired,
        boolean existingAccount
) {
}