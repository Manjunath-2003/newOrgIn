package com.spaisingtech.authservice.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Filter responsible for resolving and propagating a traceId for each request.
 * Reads traceId from traceparent header or generates one if missing,
 * stores it in MDC for logging, and adds traceparent to the response for tracing.
 */

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TRACEPARENT_HEADER = "traceparent";
    public static final String MDC_TRACE_ID_KEY = "traceId";
    public static final String MDC_SPAN_ID_KEY = "spanId";

    private static final String DEFAULT_VERSION = "00";
    private static final String DEFAULT_FLAGS = "01";
    private static final Pattern TRACEPARENT_PATTERN = Pattern.compile(
            "^[0-9a-f]{2}-([0-9a-f]{32})-([0-9a-f]{16})-([0-9a-f]{2})$",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        TraceContext context = resolveTraceContext(request);
        MDC.put(MDC_TRACE_ID_KEY, context.traceId());
        MDC.put(MDC_SPAN_ID_KEY, context.spanId());
        request.setAttribute(MDC_TRACE_ID_KEY, context.traceId());
        request.setAttribute(MDC_SPAN_ID_KEY, context.spanId());
        response.setHeader(TRACEPARENT_HEADER, context.traceparent());

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_TRACE_ID_KEY);
            MDC.remove(MDC_SPAN_ID_KEY);
        }
    }

    private TraceContext resolveTraceContext(HttpServletRequest request) {
        String traceparent = request.getHeader(TRACEPARENT_HEADER);
        TraceContext parsed = parseTraceparent(traceparent);
        if (parsed != null) {
            String spanId = generateHexId(16);
            String newTraceparent = DEFAULT_VERSION + "-" + parsed.traceId() + "-" + spanId + "-" + parsed.flags();
            return new TraceContext(newTraceparent, parsed.traceId(), spanId, parsed.flags());
        }
        String traceId = generateHexId(32);
        String spanId = generateHexId(16);
        String newTraceparent = DEFAULT_VERSION + "-" + traceId + "-" + spanId + "-" + DEFAULT_FLAGS;
        return new TraceContext(newTraceparent, traceId, spanId, DEFAULT_FLAGS);
    }

    public static String extractTraceIdFromTraceparent(String traceparent) {
        TraceContext parsed = parseTraceparent(traceparent);
        return parsed != null ? parsed.traceId() : null;
    }

    private static TraceContext parseTraceparent(String traceparent) {
        if (traceparent == null || traceparent.isBlank()) {
            return null;
        }
        var matcher = TRACEPARENT_PATTERN.matcher(traceparent.trim());
        if (!matcher.matches()) {
            return null;
        }
        return new TraceContext(traceparent, matcher.group(1), matcher.group(2), matcher.group(3));
    }

    private String generateHexId(int length) {
        String value = UUID.randomUUID().toString().replace("-", "");
        if (value.length() >= length) {
            return value.substring(0, length);
        }
        StringBuilder builder = new StringBuilder(value);
        while (builder.length() < length) {
            builder.append(UUID.randomUUID().toString().replace("-", ""));
        }
        return builder.substring(0, length);
    }

    private record TraceContext(String traceparent, String traceId, String spanId, String flags) {}
}
