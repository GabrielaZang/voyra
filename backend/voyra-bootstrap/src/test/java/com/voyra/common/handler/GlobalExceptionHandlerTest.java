package com.voyra.common.handler;

import com.voyra.common.ApiResponse;
import com.voyra.common.BusinessException;
import com.voyra.common.ErrorCode;
import com.voyra.common.ResourceNotFoundException;
import com.voyra.common.filter.TraceIdFilter;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Set;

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
                .addFilters(new TraceIdFilter())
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
    void methodArgumentNotValidExceptionShouldReturnBadRequestWithValidationError() throws Exception {
        mockMvc.perform(get("/test/method-argument-not-valid")
                        .header("X-Trace-Id", "validation-trace-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value("productId must not be blank"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.traceId").value("validation-trace-1"));
    }

    @Test
    void constraintViolationExceptionShouldReturnBadRequestWithValidationError() throws Exception {
        mockMvc.perform(get("/test/constraint-violation")
                        .header("X-Trace-Id", "validation-trace-2"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value("pageSize must be between 1 and 100"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.traceId").value("validation-trace-2"));
    }

    @Test
    void bindExceptionShouldReturnBadRequestWithValidationError() throws Exception {
        mockMvc.perform(get("/test/bind-exception")
                        .header("X-Trace-Id", "validation-trace-3"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value("keyword length is invalid"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.traceId").value("validation-trace-3"));
    }

    @Test
    void httpMessageNotReadableExceptionShouldReturnBadRequestWithValidationError() throws Exception {
        mockMvc.perform(get("/test/message-not-readable")
                        .header("X-Trace-Id", "validation-trace-4"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_ERROR.getCode()))
                .andExpect(jsonPath("$.message").value("Malformed JSON request"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.traceId").value("validation-trace-4"));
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

        @GetMapping("/test/method-argument-not-valid")
        public ApiResponse<String> methodArgumentNotValid() throws Exception {
            MethodParameter methodParameter = new MethodParameter(
                    TestController.class.getDeclaredMethod("methodArgumentNotValidTarget", String.class), 0);
            BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
            bindingResult.addError(new FieldError("request", "productId", "productId must not be blank"));
            throw new MethodArgumentNotValidException(methodParameter, bindingResult);
        }

        @GetMapping("/test/constraint-violation")
        public ApiResponse<String> constraintViolation() {
            throw new ConstraintViolationException("pageSize must be between 1 and 100", Set.of());
        }

        @GetMapping("/test/bind-exception")
        public ApiResponse<String> bindException() throws Exception {
            BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
            bindingResult.addError(new FieldError("request", "keyword", "keyword length is invalid"));
            throw new BindException(bindingResult);
        }

        @GetMapping("/test/message-not-readable")
        public ApiResponse<String> messageNotReadable() {
            throw new HttpMessageNotReadableException("Malformed JSON request", new IllegalStateException("parse failure"));
        }

        @GetMapping("/test/unexpected-exception")
        public ApiResponse<String> unexpectedException() {
            throw new IllegalStateException("unexpected test failure");
        }

        private void methodArgumentNotValidTarget(String productId) {
        }
    }
}
