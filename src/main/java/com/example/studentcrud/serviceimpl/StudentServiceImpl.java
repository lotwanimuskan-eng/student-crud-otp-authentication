package com.example.studentcrud.serviceimpl;

import com.example.studentcrud.dto.StudentDTO;
import com.example.studentcrud.model.Student;
import com.example.studentcrud.repository.StudentRepository;
import com.example.studentcrud.service.StudentService;
import com.example.studentcrud.service.EmailService;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.mail.MailException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository repository;

    private final EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private static final Logger logger =
            LoggerFactory.getLogger(StudentServiceImpl.class);

    public StudentServiceImpl(
            StudentRepository repository,
            EmailService emailService) {

        this.repository = repository;
        this.emailService = emailService;
    }

    // CREATE STUDENT
    @Override
    public StudentDTO addStudent(StudentDTO studentDTO) {

        // Check duplicate email
        if (repository.existsByEmail(studentDTO.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        // Check duplicate mobile number
        if (repository.existsByMobileNo(studentDTO.getMobileNo())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mobile number already exists");
        }

        Student student = convertToEntity(studentDTO);

        Student savedStudent = repository.save(student);

        // Send welcome email after saving student
        try {

            emailService.sendWelcomeEmail(
                    savedStudent.getEmail(),
                    savedStudent.getName()
            );

            logger.info("Welcome email sent for student ID: {}",
                    savedStudent.getId());

        } catch (MailException e) {

            logger.error("Welcome email failed for student ID: {}",
                    savedStudent.getId(), e);
        }

        return convertToDTO(savedStudent);
    }

    // GET ALL STUDENTS
    @Override
    public List<StudentDTO> getAllStudents() {

        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET STUDENT BY ID
    @Override
    public StudentDTO getStudent(Long id) {

        Student student = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        return convertToDTO(student);
    }

    // UPDATE STUDENT
    @Override
    public StudentDTO updateStudent(
            Long id, StudentDTO studentDTO) {

        Student existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        // Check duplicate email excluding current student
        if (repository.existsByEmailAndIdNot(
                studentDTO.getEmail(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        // Check duplicate mobile excluding current student
        if (repository.existsByMobileNoAndIdNot(
                studentDTO.getMobileNo(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mobile number already exists");
        }

        existing.setName(studentDTO.getName());
        existing.setDepartment(studentDTO.getDepartment());
        existing.setMarks(studentDTO.getMarks());
        existing.setEmail(studentDTO.getEmail());
        existing.setMobileNo(studentDTO.getMobileNo());

        // Update password only if provided
        if (studentDTO.getPassword() != null) {

            existing.setPassword(
                    encodePassword(studentDTO.getPassword()));
        }

        Student updatedStudent = repository.save(existing);

        return convertToDTO(updatedStudent);
    }

    // DELETE STUDENT
    @Override
    public String deleteStudent(Long id) {

        Student student = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"));

        repository.delete(student);

        return "Student deleted successfully";
    }

    // ENTITY TO DTO CONVERSION
    private StudentDTO convertToDTO(Student student) {

        return new StudentDTO(
                student.getId(),
                student.getName(),
                student.getDepartment(),
                student.getMarks(),
                student.getEmail(),
                student.getMobileNo(),
                student.getCreatedAt()
        );
    }

    // DTO TO ENTITY CONVERSION
    private Student convertToEntity(StudentDTO studentDTO) {

        Student student = new Student();

        student.setName(studentDTO.getName());
        student.setDepartment(studentDTO.getDepartment());
        student.setMarks(studentDTO.getMarks());
        student.setEmail(studentDTO.getEmail());
        student.setMobileNo(studentDTO.getMobileNo());

        // Hash password before saving
        student.setPassword(
                encodePassword(studentDTO.getPassword()));

        return student;
    }

    // PASSWORD VALIDATION AND HASHING
    private String encodePassword(String password) {

        if (password == null || password.isBlank()
                || password.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes");
        }

        return passwordEncoder.encode(password);
    }
}