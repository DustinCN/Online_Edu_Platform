package com.onlineedu;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlineedu.common.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.HandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class ExceptionHandlingTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void internalFailureKeepsStackTraceOutOfResponse(CapturedOutput output) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/courses/private-value");
        request.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/api/courses/{id}");
        var response = handler.handleUnexpected(new IllegalStateException("TEST_ONLY"), request);
        assertThat(response.getStatusCodeValue()).isEqualTo(500);
        assertThat(response.getBody().getCode()).isEqualTo(500);
        assertThat(new ObjectMapper().writeValueAsString(response.getBody()))
                .doesNotContain("TEST_ONLY", "IllegalStateException", "private-value");
        assertThat(output.getAll()).contains("ERROR", "route=/api/courses/{id}", "TEST_ONLY")
                .doesNotContain("private-value");
    }

    @Test
    void duplicateKeyDoesNotLogTheConflictingValue(CapturedOutput output) {
        var response = handler.handleDuplicateKey(new DuplicateKeyException("private-id-value"));
        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        assertThat(output.getAll()).contains("WARN").doesNotContain("private-id-value");
    }
}
