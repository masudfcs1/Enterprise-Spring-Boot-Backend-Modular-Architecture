package com.company.platform.shared.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_HEADER = "X-Correlation-Id";
    public static final String ORGANIZATION_HEADER = "X-Organization-Id";
    public static final String MDC_CORRELATION_ID = "correlationId";
    public static final String MDC_ORGANIZATION_ID = "organizationId";
    public static final String MDC_REQUEST_URI = "requestUri";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String correlationId = request.getHeader(CORRELATION_HEADER);
        if (!StringUtils.hasText(correlationId) || correlationId.length() > 128) {
            correlationId = UUID.randomUUID().toString();
        }
        String orgId = request.getHeader(ORGANIZATION_HEADER);

        MDC.put(MDC_CORRELATION_ID, correlationId);
        MDC.put(MDC_REQUEST_URI, request.getRequestURI());
        if (StringUtils.hasText(orgId) && orgId.length() <= 64) {
            MDC.put(MDC_ORGANIZATION_ID, orgId);
        }
        response.setHeader(CORRELATION_HEADER, correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_CORRELATION_ID);
            MDC.remove(MDC_ORGANIZATION_ID);
            MDC.remove(MDC_REQUEST_URI);
            MDC.remove("userId");
        }
    }
}
