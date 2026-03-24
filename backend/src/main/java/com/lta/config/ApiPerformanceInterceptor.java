package com.lta.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class ApiPerformanceInterceptor implements HandlerInterceptor {

    private static final long SLOW_API_THRESHOLD = 3000;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("_startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Long startTime = (Long) request.getAttribute("_startTime");
        if (startTime != null) {
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed > SLOW_API_THRESHOLD) {
                log.warn("[SLOW-API] {} {} took {}ms", request.getMethod(), request.getRequestURI(), elapsed);
            }
        }
    }
}
