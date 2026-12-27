package com.voyra.common;

import com.voyra.common.advice.TraceIdResponseAdvice;
import com.voyra.common.filter.TraceIdFilter;
import com.voyra.common.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TraceIdFlowTest {

    private static final String UUID_PATTERN =
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$";

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new TraceIdResponseAdvice(), new GlobalExceptionHandler())
                .addFilters(new TraceIdFilter())
                .build();
    }

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void validTraceIdHeaderShouldBePassedToNormalResponse() throws Exception {
        mockMvc.perform(get("/test/ok").header("X-Trace-Id", "upstream-trace-123"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.SUCCESS.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.SUCCESS.getMessage()))
                .andExpect(jsonPath("$.data").value("OK"))
                .andExpect(jsonPath("$.traceId").value("upstream-trace-123"));
    }

    @Test
    void missingTraceIdHeaderShouldGenerateUuidTraceId() throws Exception {
        mockMvc.perform(get("/test/ok"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.traceId").value(matchesPattern(UUID_PATTERN)));
    }

    @Test
    void exceptionResponseShouldCarryTraceId() throws Exception {
        mockMvc.perform(get("/test/business-exception").header("X-Trace-Id", "error-trace-456"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.RESOURCE_NOT_FOUND.getCode()))
                .andExpect(jsonPath("$.message").value("product is not available"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.traceId").value("error-trace-456"));
    }

    @Test
    void mdcShouldBeClearedAfterRequestCompletion() throws Exception {
        mockMvc.perform(get("/test/ok").header("X-Trace-Id", "cleanup-trace-789"))
                .andExpect(status().isOk());
        assertNull(MDC.get("traceId"));

        mockMvc.perform(get("/test/business-exception").header("X-Trace-Id", "cleanup-error-trace"))
                .andExpect(status().isNotFound());
        assertNull(MDC.get("traceId"));
    }

    @Test
    void sequentialRequestsShouldNotCrossContaminateTraceId() throws Exception {
        mockMvc.perform(get("/test/ok").header("X-Trace-Id", "trace-a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.traceId").value("trace-a"));
        assertNull(MDC.get("traceId"));

        mockMvc.perform(get("/test/ok").header("X-Trace-Id", "trace-b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.traceId").value("trace-b"));
        assertNull(MDC.get("traceId"));
    }

    @Test
    void blankTraceIdHeaderShouldGenerateUuidTraceId() throws Exception {
        mockMvc.perform(get("/test/ok").header("X-Trace-Id", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.traceId").value(matchesPattern(UUID_PATTERN)));
    }

    @Test
    void overlongTraceIdHeaderShouldGenerateUuidTraceId() throws Exception {
        String overlongTraceId = "a".repeat(65);
        mockMvc.perform(get("/test/ok").header("X-Trace-Id", overlongTraceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.traceId").value(matchesPattern(UUID_PATTERN)))
                .andExpect(jsonPath("$.traceId").value(not(overlongTraceId)));
    }

    @RestController
    static class TestController {

        @GetMapping("/test/ok")
        public ApiResponse<String> ok() {
            return ApiResponse.success("OK");
        }

        @GetMapping("/test/business-exception")
        public ApiResponse<String> businessException() {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "product is not available");
        }
    }
}
