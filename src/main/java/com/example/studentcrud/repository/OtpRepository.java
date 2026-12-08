package com.example.studentcrud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.studentcrud.model.OtpVerification;

import java.util.Optional;

@Repository
public interface OtpRepository
        extends JpaRepository<OtpVerification, Long> {

    // Find OTP details using registered email
    Optional<OtpVerification> findByEmail(String email);
}