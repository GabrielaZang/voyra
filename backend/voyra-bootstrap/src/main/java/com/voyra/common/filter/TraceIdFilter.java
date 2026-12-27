package com.voyra.common.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceIdFilter implements Filter {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String TRACE_ID_MDC_KEY = "traceId";
    private static final int MAX_TRACE_ID_LENGTH = 64;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String headerTraceId = ((HttpServletRequest) request).getHeader(TRACE_ID_HEADER);
        MDC.put(TRACE_ID_MDC_KEY, resolveTraceId(headerTraceId));
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    private String resolveTraceId(String headerTraceId) {
        if (headerTraceId != null) {
            String candidate = headerTraceId.trim();
            if (!candidate.isEmpty() && candidate.length() <= MAX_TRACE_ID_LENGTH) {
                return candidate;
            }
        }
        return UUID.randomUUID().toString();
    }
}
