package com.mfa.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    /**
     * Optional 6-digit TOTP code.
     * Required when the account has 2FA enabled; ignored otherwise.
     */
    private String totpCode;
}
