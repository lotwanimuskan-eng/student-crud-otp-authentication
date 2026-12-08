package com.example.studentcrud.controller;

import com.example.studentcrud.dto.LoginDTO;
import com.example.studentcrud.dto.VerifyOtpDTO;
import com.example.studentcrud.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // LOGIN AND SEND OTP
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginDTO loginDTO) {

        String message = authService.login(loginDTO);

        return ResponseEntity.ok(
                Map.of(
                        "message", message,
                        "otpRequired", true
                )
        );
    }

    // VERIFY OTP AND COMPLETE LOGIN
    @PostMapping("/verifywithotp")
    public ResponseEntity<Map<String, Object>> verifyOtp(
            @Valid @RequestBody VerifyOtpDTO verifyOtpDTO) {

        String message = authService.verifyOtp(verifyOtpDTO);

        return ResponseEntity.ok(
                Map.of(
                        "message", message,
                        "verified", true
                )
        );
    }
}