package com.groupf.towerdefense.backend.logging;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiLoggingInterceptor implements HandlerInterceptor {
  private static final Logger log = LoggerFactory.getLogger(ApiLoggingInterceptor.class);

  private static final String ATTR_START_NANOS = ApiLoggingInterceptor.class.getName() + ".startNanos";

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    String uri = request.getRequestURI();
    if (uri != null && uri.startsWith("/api/")) {
      request.setAttribute(ATTR_START_NANOS, System.nanoTime());
    }
    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request,
      HttpServletResponse response,
      Object handler,
      @Nullable Exception ex) {

    String uri = request.getRequestURI();
    if (uri == null || !uri.startsWith("/api/")) {
      return;
    }

    long start = 0L;
    Object startObj = request.getAttribute(ATTR_START_NANOS);
    if (startObj instanceof Long l) {
      start = l;
    }

    long elapsedMs = start == 0L ? -1L : (System.nanoTime() - start) / 1_000_000L;

    Principal principal = request.getUserPrincipal();
    String user = principal == null ? "anonymous" : principal.getName();

    boolean hasAuthHeader = request.getHeader("Authorization") != null;

    int status = response.getStatus();
    String method = request.getMethod();

    if (ex != null) {
      log.warn(
          "API {} {} -> {} ({}ms) user={} authHeaderPresent={} error={}",
          method,
          uri,
          status,
          elapsedMs,
          user,
          hasAuthHeader,
          ex.getClass().getSimpleName());
      return;
    }

    log.info(
        "API {} {} -> {} ({}ms) user={} authHeaderPresent={}",
        method,
        uri,
        status,
        elapsedMs,
        user,
        hasAuthHeader);
  }
}
