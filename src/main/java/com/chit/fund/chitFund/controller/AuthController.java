package com.chit.fund.chitFund.controller;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chit.fund.chitFund.domain.LoginRequest;
import com.chit.fund.chitFund.domain.OtpRequest;
import com.chit.fund.chitFund.domain.RegisterRequest;
import com.chit.fund.chitFund.domain.TokenResponse;
import com.chit.fund.chitFund.dto.PhoneChangeConfirm;
import com.chit.fund.chitFund.dto.PhoneChangeRequest;
import com.chit.fund.chitFund.dto.ResetRequest;
import com.chit.fund.chitFund.service.AuthService;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@SecurityRequirements // io.swagger.v3.oas.annotations.security.SecurityRequirements; empty = no auth
                      // needed
@Tag(name = "Auth")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;

    @PostMapping("/register/request-otp")
    public Map<String, String> requestOtp(@Valid @RequestBody OtpRequest r) {
        auth.requestRegistrationOtp(r.phone());
        return Map.of("message", "If this number is eligible, a code has been sent");
    }

    @PostMapping("/register/complete")
    public Map<String, String> complete(@Valid @RequestBody RegisterRequest r) {
        auth.completeRegistration(r.phone(), r.otp(), r.password());
        return Map.of("message", "Registration complete. You can log in now");
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest r) {
        return new TokenResponse(auth.login(r.phone(), r.password()));
    }

    @PostMapping("/password/forgot")
    public Map<String, String> forgot(@Valid @RequestBody OtpRequest r) {
        auth.requestPasswordReset(r.phone());
        return Map.of("message", "If this number is eligible, a code has been sent");
    }

    @PostMapping("/password/reset")
    public Map<String, String> reset(@Valid @RequestBody ResetRequest r) {
        auth.resetPassword(r.phone(), r.otp(), r.newPassword());
        return Map.of("message", "Password updated. Please log in again");
    }

    @PostMapping("/phone/request")
    public Map<String, String> requestPhone(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PhoneChangeRequest r) {
        auth.requestPhoneChange(Long.valueOf(jwt.getSubject()), r.currentPassword(), r.newPhone());
        return Map.of("message", "If the number can be used, a code has been sent to it");
    }

    @PostMapping("/phone/confirm")
    public Map<String, String> confirmPhone(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PhoneChangeConfirm r) {
        auth.confirmPhoneChange(Long.valueOf(jwt.getSubject()), r.otp());
        return Map.of("message", "Phone number updated. Please log in again");
    }
}
