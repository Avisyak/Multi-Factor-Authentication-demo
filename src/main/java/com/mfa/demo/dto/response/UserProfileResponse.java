package com.mfa.demo.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class UserProfileResponse {
    private Long    id;
    private String  username;
    private String  email;
    private String  role;
    private boolean totpEnabled;
    private Instant createdAt;
    private Instant updatedAt;
}
