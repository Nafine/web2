package se.ifmo.filter;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@WebFilter(urlPatterns = "/main")
public class RateLimiterFilter extends HttpFilter {
    private final Duration refreshPeriod = Duration.ofSeconds(5);

    private final RateLimiterConfig rateLimiterConfig = RateLimiterConfig.custom()
            .limitRefreshPeriod(refreshPeriod)
            .timeoutDuration(Duration.ZERO)
            .limitForPeriod(10)
            .build();
    private final RateLimiterRegistry rateLimiterRegistry = RateLimiterRegistry.of(rateLimiterConfig);
    private final Map<String, ScheduledFuture<?>> cleanupTasks = new HashMap<>();
    ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(100);

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws IOException, ServletException {
        String host = request.getRemoteHost();

        ScheduledFuture<?> previous = cleanupTasks.get(host);
        if (previous != null) {
            previous.cancel(false);
        }

        RateLimiter rateLimiter = rateLimiterRegistry.rateLimiter(host);

        if (rateLimiter.acquirePermission()) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Too many requests. Please try again later.");
        }

        ScheduledFuture<?> newTask = scheduler.schedule(() -> {
            System.out.println("Cleaning up rate limiter for host: " + host);
            rateLimiterRegistry.remove(host);
            cleanupTasks.remove(host);
        }, refreshPeriod.getSeconds(), TimeUnit.SECONDS);

        cleanupTasks.put(host, newTask);
    }
}
