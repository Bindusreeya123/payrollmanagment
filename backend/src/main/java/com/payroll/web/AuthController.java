package com.payroll.web;

import com.payroll.config.AuthInterceptor;
import com.payroll.config.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // Demo users. Replace with a users table + hashed passwords (Spring Security/JWT) for production.
    private static final Map<String, String[]> USERS = Map.of(
        "hr", new String[]{"hr123", "HR"},
        "manager", new String[]{"manager123", "MANAGER"});

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> body) {
        String name = body.getOrDefault("username", "");
        String[] u = USERS.get(name);
        if (u == null || !u[0].equals(body.get("password")))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong username or password.");
        String token = UUID.randomUUID().toString();
        AuthInterceptor.SESSIONS.put(token, new AuthUser(name, u[1]));
        return Map.of("token", token, "username", name, "role", u[1]);
    }
}
