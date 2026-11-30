package com.payroll.config;

import com.payroll.web.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token check + role rules:
 *  - every /api call except login needs a valid token
 *  - approve/reject payroll: MANAGER only
 *  - any other write (POST/PUT/DELETE): HR only
 *  - GET: both roles
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final Map<String, AuthUser> SESSIONS = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        String path = req.getRequestURI();
        if (path.equals("/api/auth/login") || req.getMethod().equals("OPTIONS")) return true;

        String h = req.getHeader("Authorization");
        AuthUser user = (h != null && h.startsWith("Bearer ")) ? SESSIONS.get(h.substring(7)) : null;
        if (user == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in.");

        boolean approvalAction = path.matches("/api/payroll/runs/\\d+/(approve|reject)");
        boolean write = !req.getMethod().equals("GET");
        if (approvalAction && !user.role().equals("MANAGER"))
            throw new ApiException(HttpStatus.FORBIDDEN, "Only an authorized manager can approve or reject payroll.");
        if (write && !approvalAction && !user.role().equals("HR"))
            throw new ApiException(HttpStatus.FORBIDDEN, "Only HR can make this change.");

        req.setAttribute("user", user);
        return true;
    }
}
