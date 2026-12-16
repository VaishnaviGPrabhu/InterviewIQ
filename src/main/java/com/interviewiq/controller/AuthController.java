package com.interviewiq.controller;

import com.interviewiq.dto.auth.LoginRequest;
import com.interviewiq.dto.auth.RegisterRequest;
import com.interviewiq.dto.auth.UserProfileResponse;
import com.interviewiq.dto.common.MessageResponse;
import com.interviewiq.security.SecurityUtils;
import com.interviewiq.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserProfileResponse created = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<UserProfileResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        UserProfileResponse profile = authService.login(request, httpRequest, httpResponse);
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(HttpServletRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(new MessageResponse("Logged out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> currentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(authService.getProfileByUserId(userId));
    }
}
