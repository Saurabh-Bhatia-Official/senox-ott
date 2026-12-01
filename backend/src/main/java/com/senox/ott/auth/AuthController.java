package com.senox.ott.auth;

import com.senox.ott.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return ApiResponse.ok("Registration successful", authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request,
                                                    HttpServletRequest httpRequest) {
        return ApiResponse.ok("Login processed", authService.login(request, httpRequest.getRemoteAddr()));
    }

    @PostMapping("/otp/send")
    public ApiResponse<Map<String, Object>> sendOtp(@Valid @RequestBody AuthDtos.OtpSendRequest request) {
        return ApiResponse.ok("OTP dispatched", authService.sendOtp(request));
    }

    @PostMapping("/otp/verify")
    public ApiResponse<Void> verifyOtp(@Valid @RequestBody AuthDtos.OtpVerifyRequest request) {
        authService.verifyOtp(request);
        return ApiResponse.ok("OTP verified", null);
    }

    @PostMapping("/password/reset")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody AuthDtos.PasswordResetRequest request) {
        authService.resetPassword(request);
        return ApiResponse.ok("Password updated", null);
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthDtos.AuthResponse> refresh(@Valid @RequestBody AuthDtos.RefreshTokenRequest request) {
        return ApiResponse.ok("Token refreshed", authService.refresh(request));
    }
}
