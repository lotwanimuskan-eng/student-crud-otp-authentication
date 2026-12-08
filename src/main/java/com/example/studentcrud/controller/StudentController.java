package com.example.studentcrud.controller;

import com.example.studentcrud.dto.StudentDTO;
import com.example.studentcrud.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // CREATE STUDENT
    @PostMapping
    public ResponseEntity<StudentDTO> addStudent(
            @Valid @RequestBody StudentDTO studentDTO) {

        StudentDTO savedStudent =
                studentService.addStudent(studentDTO);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedStudent);
    }

    // GET ALL STUDENTS
    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents() {

        return ResponseEntity.ok(
                studentService.getAllStudents());
    }

    // GET STUDENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                studentService.getStudent(id));
    }

    // UPDATE STUDENT
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentDTO studentDTO) {

        return ResponseEntity.ok(
                studentService.updateStudent(id, studentDTO));
    }

    // DELETE STUDENT
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                studentService.deleteStudent(id));
    }
}