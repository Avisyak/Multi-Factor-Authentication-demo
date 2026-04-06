package com.mfa.demo.service;

import com.mfa.demo.dto.response.TotpSetupResponse;

public interface TotpService {

    /** Step 1 – generate a new secret and return the QR code. */
    TotpSetupResponse initiateSetup(String username);

    /** Step 2 – user scanned the QR and submits first code to confirm. */
    void enableTotp(String username, String code);

    /** Remove TOTP entirely. */
    void disableTotp(String username);

    /** Verify a code (used during login or stand-alone verification). */
    boolean verify(String username, String code);
}
