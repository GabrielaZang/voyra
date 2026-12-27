package com.voyra.common.handler;

import com.voyra.common.ApiResponse;
import com.voyra.common.BusinessException;
import com.voyra.common.ErrorCode;
import com.voyra.common.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void businessExceptionShouldReturnCarriedErrorCodeAndStatus() throws Exception {
        mockMvc.perform(get("/test/business-exception"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.RESOURCE_NOT_FOUND.getCode()))
                .andExpect(jsonPath("$.message").value("product is not available"))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void resourceNotFoundExceptionShouldReturnNotFoundResponse() throws Exception {
        mockMvc.perform(get("/test/resource-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.RESOURCE_NOT_FOUND.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.RESOURCE_NOT_FOUND.getMessage()))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void methodNotSupportedExceptionShouldReturnMethodNotAllowedWithSystemError() throws Exception {
        mockMvc.perform(post("/test/ok"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.SYSTEM_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.SYSTEM_ERROR.getMessage()))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void noResourceFoundExceptionShouldReturnNotFoundWithSystemError() throws Exception {
        mockMvc.perform(get("/test/no-resource-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.SYSTEM_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.SYSTEM_ERROR.getMessage()))
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void unexpectedExceptionShouldReturnInternalServerErrorWithSystemError() throws Exception {
        mockMvc.perform(get("/test/unexpected-exception"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.SYSTEM_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value(ErrorCode.SYSTEM_ERROR.getMessage()))
                .andExpect(jsonPath("$.data").value(nullValue()));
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

        @GetMapping("/test/resource-not-found")
        public ApiResponse<String> resourceNotFound() {
            throw new ResourceNotFoundException(ErrorCode.RESOURCE_NOT_FOUND.getMessage());
        }

        @GetMapping("/test/no-resource-found")
        public ApiResponse<String> noResourceFound() throws NoResourceFoundException {
            throw new NoResourceFoundException(HttpMethod.GET, "/missing-resource");
        }

        @GetMapping("/test/unexpected-exception")
        public ApiResponse<String> unexpectedException() {
            throw new IllegalStateException("unexpected test failure");
        }
    }
}
