package com.nttdata.banking.ledger.infrastructure.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Component
@Order(-1)
public class LoggingFilter implements WebFilter {

    private static final String TRACE_ID_HEADER = "X-Request-ID";
    private static final String FORWARDED_FOR_HEADER = "X-Forwarded-For";
    private static final Pattern UUID_PATTERN =
        Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String traceId = resolveTraceId(request);
        String clientIp = resolveClientIp(request);
        long startTime = System.currentTimeMillis();

        exchange.getResponse().getHeaders().add(TRACE_ID_HEADER, traceId);
        putMdc(traceId, clientIp);
        logRequest(request, clientIp, traceId);

        return chain.filter(exchange)
            .contextWrite(ctx -> ctx.put("traceId", traceId).put("clientIp", clientIp))
            .doFinally(signal -> {
                MDC.put("traceId", traceId);
                MDC.put("clientIp", clientIp);
                logResponse(request, exchange, traceId, startTime);
                MDC.clear();
            });
    }

    private String resolveTraceId(ServerHttpRequest request) {
        return Optional.ofNullable(request.getHeaders().getFirst(TRACE_ID_HEADER))
            .filter(v -> UUID_PATTERN.matcher(v).matches())
            .orElseGet(() -> UUID.randomUUID().toString());
    }

    private String resolveClientIp(ServerHttpRequest request) {
        return Optional.ofNullable(request.getHeaders().getFirst(FORWARDED_FOR_HEADER))
            .map(h -> h.split(",")[0].trim())
            .orElseGet(() -> Optional.ofNullable(request.getRemoteAddress())
                .map(addr -> addr.getAddress().getHostAddress())
                .orElse("unknown"));
    }

    private void putMdc(String traceId, String clientIp) {
        MDC.put("traceId", traceId);
        MDC.put("clientIp", clientIp);
    }

    private String resolveUri(ServerHttpRequest request) {
        String query = request.getURI().getRawQuery();
        return query != null && !query.isBlank()
            ? request.getURI().getPath() + "?" + query
            : request.getURI().getPath();
    }

    private void logRequest(ServerHttpRequest request, String clientIp, String traceId) {
        log.info("REQUEST method={} uri={} ip={} traceId={}",
            request.getMethod(), resolveUri(request), clientIp, traceId);
    }

    private void logResponse(ServerHttpRequest request, ServerWebExchange exchange, String traceId, long startTime) {
        long elapsed = System.currentTimeMillis() - startTime;
        int status = exchange.getResponse().getStatusCode() != null
            ? exchange.getResponse().getStatusCode().value() : 0;
        log.info("RESPONSE method={} uri={} status={} duration={}ms traceId={}",
            request.getMethod(), resolveUri(request), status, elapsed, traceId);
    }
}
