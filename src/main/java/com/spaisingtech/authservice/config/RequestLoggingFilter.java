package com.spaisingtech.authservice.config;

import com.spaisingtech.authservice.api.TraceIdFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Global request logging filter for the Auth Service.
 * Logs method, path, status, duration, and trace context.
 */

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        long startNanos = System.nanoTime();
        String method = request.getMethod();
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String clientIp = resolveClientIp(request);
        String userAgent = Optional.ofNullable(request.getHeader("User-Agent")).orElse("-");
        String traceId = MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
        String spanId = MDC.get(TraceIdFilter.MDC_SPAN_ID_KEY);

        log.info("Request started method={} path={} query={} clientIp={} userAgent={} traceId={} spanId={}",
                method, path, query, clientIp, userAgent, traceId, spanId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            int status = response.getStatus();
            log.info("Request completed method={} path={} status={} durationMs={} traceId={} spanId={}",
                    method, path, status, durationMs, traceId, spanId);
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
