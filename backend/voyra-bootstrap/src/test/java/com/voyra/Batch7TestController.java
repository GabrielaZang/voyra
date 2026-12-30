package com.voyra;

import com.voyra.common.ApiResponse;
import com.voyra.common.BusinessException;
import com.voyra.common.ErrorCode;
import com.voyra.common.page.PageQuery;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Batch7TestController {

    @GetMapping("/test/page")
    public ApiResponse<PageQuery> page(@Valid PageQuery pageQuery) {
        return ApiResponse.success(pageQuery);
    }

    @PostMapping("/test/valid")
    public ApiResponse<String> valid(@Valid @RequestBody ValidRequest request) {
        return ApiResponse.success(request.name());
    }

    @PostMapping("/test/json")
    public ApiResponse<String> json(@RequestBody ValidRequest request) {
        return ApiResponse.success(request.name());
    }

    @GetMapping("/test/business-ex")
    public ApiResponse<String> businessException() {
        throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "business failure");
    }

    @GetMapping("/test/runtime-ex")
    public ApiResponse<String> runtimeException() {
        throw new RuntimeException("internal runtime failure");
    }

    public record ValidRequest(@NotBlank(message = "name must not be blank") String name) {
    }
}
