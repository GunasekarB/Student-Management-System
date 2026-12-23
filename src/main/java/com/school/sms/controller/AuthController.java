package com.school.sms.controller;

import com.school.sms.dto.CurrentUserResponse;
import com.school.sms.dto.LoginRequest;
import com.school.sms.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    
    public AuthController(AuthService authService) {
		super();
		this.authService = authService;
	}

	@PostMapping("/login")
    public CurrentUserResponse login(@Valid @RequestBody LoginRequest request,
                                     HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        return authService.login(request, httpRequest, httpResponse);
    }

    @GetMapping("/me")
    public CurrentUserResponse me(Authentication authentication) {
        return authService.describe(authentication.getName());
    }
    // Logout (POST /api/auth/logout) is handled by Spring Security, see SecurityConfig.
}
