package com.voyra.common;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraceIdLogPatternTest {

    private LoggerContext loggerContext;
    private ByteArrayOutputStream output;
    private Logger logger;

    @BeforeEach
    void setUp() throws IOException {
        String correlationPattern = loadCorrelationPattern();

        LoggerContext defaultLoggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        loggerContext = new LoggerContext();
        loggerContext.setMDCAdapter(defaultLoggerContext.getMDCAdapter());
        loggerContext.start();
        output = new ByteArrayOutputStream();

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(loggerContext);
        encoder.setPattern(correlationPattern + "%m%n");
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();

        OutputStreamAppender<ILoggingEvent> appender = new OutputStreamAppender<>();
        appender.setContext(loggerContext);
        appender.setEncoder(encoder);
        appender.setOutputStream(output);
        appender.start();

        logger = loggerContext.getLogger("com.voyra.common.TraceIdLogPatternTest");
        logger.setLevel(Level.INFO);
        logger.setAdditive(false);
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
        if (loggerContext != null) {
            loggerContext.stop();
        }
    }

    @Test
    void logOutputShouldRenderTraceIdWhenMdcContainsTraceId() {
        MDC.put("traceId", "trace-abc123");

        logger.info("probe message");

        String logOutput = output.toString(StandardCharsets.UTF_8);
        assertTrue(logOutput.contains("[traceId=trace-abc123]"),
                "Rendered log output: [" + logOutput + "]");
    }

    @Test
    void logOutputShouldRenderNoTraceIdWhenMdcIsCleared() {
        MDC.put("traceId", "stale-trace");
        MDC.clear();

        logger.info("probe message");

        String logOutput = output.toString(StandardCharsets.UTF_8);
        assertTrue(logOutput.contains("[traceId=NO_TRACE_ID]"),
                "Rendered log output: [" + logOutput + "]");
        assertFalse(logOutput.contains("stale-trace"), logOutput);
    }

    private String loadCorrelationPattern() throws IOException {
        List<PropertySource<?>> propertySources = new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml"));
        for (PropertySource<?> propertySource : propertySources) {
            Object value = propertySource.getProperty("logging.pattern.correlation");
            if (value != null) {
                return value.toString();
            }
        }
        throw new IllegalStateException("logging.pattern.correlation is not configured in application.yml");
    }
}
