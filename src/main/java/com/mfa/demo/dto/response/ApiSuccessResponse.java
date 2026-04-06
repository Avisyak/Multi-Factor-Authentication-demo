package com.mfa.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiSuccessResponse<T> {

    @Builder.Default
    private boolean success = true;

    private String  message;
    private T       data;

    @Builder.Default
    private Instant timestamp = Instant.now();
}
