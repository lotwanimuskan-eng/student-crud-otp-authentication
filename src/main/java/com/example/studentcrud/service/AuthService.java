package com.example.studentcrud.service;

import com.example.studentcrud.dto.LoginDTO;
import com.example.studentcrud.dto.VerifyOtpDTO;

public interface AuthService {

    // Validate credentials and send OTP
    String login(LoginDTO loginDTO);

    // Verify OTP and complete login
    String verifyOtp(VerifyOtpDTO verifyOtpDTO);
}
