# Logging & Tracing

This document defines the unified logging standard and lightweight request-tracing approach for Voyra V1.0. The goal is to keep the core business chain traceable and exceptions diagnosable, while following the V1.0 lightweight architecture principle and avoiding heavy observability infrastructure.

## Scope and Principles

Voyra V1.0 uses the SLF4J + Logback stack. A unified TraceId is used to correlate HTTP requests, microservice calls, and message events for end-to-end troubleshooting.

Out of scope for V1.0:

- No Zipkin, Jaeger, or OpenTelemetry integration.
- No full Micrometer Tracing span system and no SpanId recording.
- No centralized log aggregation, collection, or alerting platform such as ELK or Loki.
- The TRACE log level is not used.

General coding rules:

- Business code uses only the SLF4J facade for logging. Direct Logback API usage and System.out output are forbidden.
- Log messages are written with SLF4J placeholders. String concatenation for log text is forbidden.
- Only key business state changes and exceptions are logged. Full request bodies, full message bodies, and large object snapshots are not printed.
- Business rule rejections and valid denials are logged at WARN; system exceptions and process interruptions are logged at ERROR.
- Sensitive information must not be written to logs.
- Log levels, output format, and tracing toggles are configurable. Nothing in this behavior is hard-coded in business code.

## Log Level Rules

V1.0 uses four log levels only; TRACE is deprecated.

- ERROR: System-level exceptions, process interruptions, and cases requiring manual intervention. Examples include order creation failure, event consumption failure, database exceptions, and core-flow errors.
- WARN: Valid business rejections and recoverable exceptions that do not block the main flow. Examples include cart limit exceeded, invalid parameters, duplicate events, and business rule denials.
- INFO: Core business nodes and state changes during event flow. Examples include payment success, order creation, event publication and consumption, and cart item cleanup.
- DEBUG: Development troubleshooting details. Disabled by default in the demo environment.

## Log Format Rules

V1.0 uses single-line plain-text logging. JSON logging is not used, to balance local readability and troubleshooting efficiency.

Standard log template:

    timestamp  level  [traceId=xxx] service=xxx - core message [optional business fields]

Examples:

    2026-12-16 21:40:00.123 INFO  [traceId=abc123] service=order-service - Order created successfully, orderId=10001
    2026-12-16 21:42:10.345 WARN  [traceId=abc456] service=cart-service - Cart item add rejected, reason=cart_limit_exceeded

Optional business field rules:

The minimum necessary business fields may be appended to a core log message for quick diagnosis. Redundant output is forbidden.

Allowed fields:

- eventType: event type.
- orderId, paymentId, cartItemId: business identifiers.
- productId, sceneId, outfitId: resource identifiers for the relevant module.
- result, failReason: execution result and failure summary.

Constraint: Complete objects, full payloads, and nested structures must never be printed.

## Log Output Strategy

- Local development: logs are written to the console.
- Demo deployment: console output remains the primary logging channel.
- V1.0 does not implement log persistence, archiving, log rotation, expiration cleanup, centralized collection, or log search.

## TraceId Propagation Rules

V1.0 maintains only a TraceId for chain correlation. A complex Span structure is not implemented.

Propagation rules:

- The gateway generates or extracts the initial TraceId through a global filter (GlobalFilter). It creates a new one when the request does not carry it, and reuses the existing one when it does.
- Each downstream microservice reads X-Trace-Id from the request header through a WebFilter or Interceptor and writes it into the SLF4J MDC.
- For OpenFeign HTTP calls between services, an interceptor is configured to propagate the X-Trace-Id header automatically.
- When publishing RabbitMQ events, the TraceId is written to the message header through the message converter.
- When consuming RabbitMQ events, the TraceId is restored from the message header into the MDC.
- When using @Async or a custom thread pool, a TaskDecorator must be configured to pass the MDC context and prevent log breaks in asynchronous threads.
- After a request or event is processed, MDC.clear() must be executed in a finally block to prevent log mixing caused by thread reuse.

Core business chain covered:

Payment success event → Order creation → Order creation event → Cart item cleanup.

## Key Logging Points

Required logging points:

- Simulated payment success or failure.
- Payment success event publication result.
- Order creation success or failure, including exception stack traces.
- Order creation event publication result.
- Completion of purchased cart item cleanup.
- Duplicate or invalid event rejection.
- All system-level exception stack traces.

Forbidden logging points:

- Ordinary list queries, page refreshes, and normal request entry and exit.
- Full request parameters, full event bodies, and large payloads.
- High-frequency logs inside loops.

## Sensitive Data Rules

The following must never be written to logs:

- Account passwords, tokens, sessions, and cookies.
- The Authorization request header.
- Private user information and personal data.
- Sensitive payment channel fields.

Allowed in logs:

- Business identifiers such as orderId, productId, and cartItemId.
- Event type, execution result, and short failure reason.

## Relationship with Configuration Management

All logging behavior is managed under the Configuration Management system:

- Global and module-level log levels.
- Log output format template.
- TraceId propagation toggle.
- Console output toggle.

The repository commits only configuration templates. Real credentials and environment-specific configuration are never committed.

## Not Supported in V1.0

- No full distributed trace visualization.
- No log monitoring or log alerting.
- No log persistence storage or archiving strategy.
- No metrics monitoring, link topology, or call graphs.

## Future Iteration Options

A later major release may add:

- Full trace tracing through Micrometer Tracing or OpenTelemetry.
- A Zipkin visualization trace panel.
- A centralized log search and analysis platform.

These capabilities are outside the V1.0 delivery scope.

## Version Note

This document is the official logging and lightweight tracing standard for Voyra V1.0. All microservices must follow this document for log format, level control, logging points, TraceId propagation, and sensitive information handling.