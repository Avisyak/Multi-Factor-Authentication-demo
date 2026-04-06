package com.mfa.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

/**
 * Unified error response returned by the global exception handler.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {

    private int                 status;
    private String              error;
    private String              message;
    private String              path;
    private Instant             timestamp;

    /** Per-field validation errors from bean validation failures. */
    private Map<String, String> fieldErrors;
}
