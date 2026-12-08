package com.example.studentcrud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.studentcrud.model.Student;

import java.util.Optional;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    // Check whether email already exists
    boolean existsByEmail(String email);

    // Check whether mobile number already exists
    boolean existsByMobileNo(String mobileNo);

    // Check duplicate email during update
    boolean existsByEmailAndIdNot(String email, Long id);

    // Check duplicate mobile number during update
    boolean existsByMobileNoAndIdNot(String mobileNo, Long id);

    // Find student by email for login authentication
    Optional<Student> findByEmail(String email);
}