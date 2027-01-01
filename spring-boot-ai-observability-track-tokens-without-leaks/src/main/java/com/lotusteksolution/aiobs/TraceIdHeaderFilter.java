package com.lotusteksolution.aiobs;

import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TraceIdHeaderFilter extends OncePerRequestFilter {

    private final Tracer tracer;

    public TraceIdHeaderFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        TraceContext context = this.tracer.currentTraceContext().context();
        if (context != null) {
            response.setHeader("X-Trace-Id", context.traceId());
        }
        filterChain.doFilter(request, response);
    }
}
