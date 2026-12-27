
package com.tomato.live.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000;

    private static final int GENERAL_LIMIT = 120;
    private static final int AUTH_LIMIT = 10;

    private final ConcurrentHashMap<String, WindowCounter> counters =
            new ConcurrentHashMap<>();

    private static class WindowCounter {
        private final long startTime;
        private final AtomicInteger count = new AtomicInteger(0);

        WindowCounter(long startTime) {
            this.startTime = startTime;
        }
    }

    private boolean isAllowed(String key, int limit) {
        long now = System.currentTimeMillis();

        WindowCounter counter = counters.compute(key, (k, old) -> {
            if (old == null || now - old.startTime >= WINDOW_MS) {
                return new WindowCounter(now);
            }
            return old;
        });

        return counter.count.incrementAndGet() <= limit;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String ip = request.getRemoteAddr();
        String path = request.getRequestURI();

        boolean authEndpoint =
                path.equals("/api/auth/login")
                        || path.equals("/api/auth/register");

        String key = ip + (authEndpoint ? ":AUTH" : ":GENERAL");

        int limit = authEndpoint ? AUTH_LIMIT : GENERAL_LIMIT;

        if (!isAllowed(key, limit)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"error\":\"Too many requests. Please try again later.\"}"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
