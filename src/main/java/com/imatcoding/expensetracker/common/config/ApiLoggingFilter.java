package com.imatcoding.expensetracker.common.config;

import com.imatcoding.expensetracker.common.constants.EndpointConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Servlet filter logging request and response for API endpoints, auto-registered
 * for all URLs since is Filter and @Component
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiLoggingFilter extends OncePerRequestFilter {

    private static final int MAX = 10_000;

    private static final List<String> BODY_BLACKLIST = List.of(
            EndpointConstants.AUTH_ENDPOINT + EndpointConstants.ALL_PATHS,
            EndpointConstants.USER_ENDPOINT
    );

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws ServletException, IOException {

        ContentCachingRequestWrapper req = new ContentCachingRequestWrapper(request, MAX);
        ContentCachingResponseWrapper res = new ContentCachingResponseWrapper(response);
        long start = System.currentTimeMillis();

        try {
            chain.doFilter(req, res);
        } finally {
            long ms = System.currentTimeMillis() - start;

            boolean sensitive = BODY_BLACKLIST.stream().anyMatch(
                    pattern -> PATH_MATCHER.match(pattern, req.getRequestURI()));

            log.info("REQ {} {}{} body={}", req.getMethod(), req.getRequestURI(),
                    processQueryString(req.getQueryString()),
                    processBody(req.getContentAsByteArray(), sensitive));
            log.info("RES {} {}ms body={}", res.getStatus(), ms,
                    processBody(res.getContentAsByteArray(), sensitive));
            res.copyBodyToResponse();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    // Helpers

    private String processQueryString(String queryString) {
        return queryString != null && !queryString.isBlank() ? "?" + queryString : "";
    }

    /**
     * Mask the body if the content is sensitive, otherwise return the body as a string.
     */
    private String processBody(byte[] body, boolean sensitive) {
        return sensitive ? "***" : new String(body, StandardCharsets.UTF_8);
    }
}
