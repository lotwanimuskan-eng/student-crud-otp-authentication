package com.example.studentcrud.serviceimpl;

import com.example.studentcrud.dto.LoginDTO;
import com.example.studentcrud.dto.VerifyOtpDTO;
import com.example.studentcrud.model.Student;
import com.example.studentcrud.model.OtpVerification;
import com.example.studentcrud.repository.StudentRepository;
import com.example.studentcrud.repository.OtpRepository;
import com.example.studentcrud.service.AuthService;
import com.example.studentcrud.service.EmailService;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.mail.MailException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final StudentRepository studentRepository;
    private final OtpRepository otpRepository;
    private final EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private final SecureRandom secureRandom =
            new SecureRandom();

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;
    private static final int RESEND_INTERVAL_SECONDS = 60;

    public AuthServiceImpl(
            StudentRepository studentRepository,
            OtpRepository otpRepository,
            EmailService emailService) {

        this.studentRepository = studentRepository;
        this.otpRepository = otpRepository;
        this.emailService = emailService;
    }

    // LOGIN AND SEND OTP
    @Override
    public String login(LoginDTO loginDTO) {

        // Find student using email
        Student student = studentRepository
                .findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"));

        // Verify password using BCrypt
        if (!passwordEncoder.matches(
                loginDTO.getPassword(),
                student.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password");
        }

        String email = student.getEmail();

        LocalDateTime now = LocalDateTime.now();

        // Retrieve existing OTP record or create a new one
        OtpVerification otpRecord = otpRepository
                .findByEmail(email)
                .orElseGet(OtpVerification::new);

        // Prevent frequent OTP requests
        if (otpRecord.getCreatedAt() != null &&
                now.isBefore(
                        otpRecord.getCreatedAt()
                                .plusSeconds(RESEND_INTERVAL_SECONDS))) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Please wait 60 seconds before requesting another OTP");
        }

        // Generate random six-digit OTP
        String otp = String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1000000));

        // Store hashed OTP
        otpRecord.setEmail(email);
        otpRecord.setOtpHash(passwordEncoder.encode(otp));
        otpRecord.setCreatedAt(now);
        otpRecord.setExpiryTime(
                now.plusMinutes(OTP_EXPIRY_MINUTES));
        otpRecord.setVerified(false);
        otpRecord.setAttempts(0);

        // Save OTP details in MySQL
        try {

            otpRepository.saveAndFlush(otpRecord);

        } catch (OptimisticLockingFailureException |
                 DataIntegrityViolationException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another login request is in progress. Please try again");
        }

        // Send OTP through Gmail
        try {

            emailService.sendOtpEmail(
                    email,
                    student.getName(),
                    otp);

        } catch (MailException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email. Please try again later");
        }

        return "OTP sent successfully to your registered email";
    }

    // VERIFY OTP
    @Override
    public String verifyOtp(VerifyOtpDTO verifyOtpDTO) {

        // Check whether student still exists
        Student student = studentRepository
                .findByEmail(verifyOtpDTO.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or OTP"));

        // Find OTP record
        OtpVerification otpRecord = otpRepository
                .findByEmail(student.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "OTP not found. Please login first"));

        // Prevent OTP reuse
        if (otpRecord.isVerified()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP has already been used");
        }

        // Check OTP expiration
        if (!LocalDateTime.now()
                .isBefore(otpRecord.getExpiryTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP has expired. Please login again");
        }

        // Check maximum attempts
        if (otpRecord.getAttempts() >= MAX_ATTEMPTS) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Maximum OTP attempts exceeded. Please login again");
        }

        // Compare entered OTP with stored OTP hash
        if (!passwordEncoder.matches(
                verifyOtpDTO.getOtp(),
                otpRecord.getOtpHash())) {

            otpRecord.setAttempts(
                    otpRecord.getAttempts() + 1);

            saveOtpRecord(otpRecord);

            int remainingAttempts =
                    MAX_ATTEMPTS - otpRecord.getAttempts();

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid OTP. Remaining attempts: "
                            + remainingAttempts);
        }

        // Mark OTP as verified
        otpRecord.setVerified(true);

        saveOtpRecord(otpRecord);

        return "Login successful";
    }

    // Save OTP record safely
    private void saveOtpRecord(OtpVerification otpRecord) {

        try {

            otpRepository.saveAndFlush(otpRecord);

        } catch (OptimisticLockingFailureException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another verification request is in progress");
        }
    }
}