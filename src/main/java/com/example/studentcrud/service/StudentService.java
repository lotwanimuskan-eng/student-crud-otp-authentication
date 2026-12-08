package com.example.studentcrud.service;

import com.example.studentcrud.dto.StudentDTO;
import java.util.List;

public interface StudentService {

    StudentDTO addStudent(StudentDTO studentDTO);

    List<StudentDTO> getAllStudents();

    StudentDTO getStudent(Long id);

    StudentDTO updateStudent(Long id, StudentDTO studentDTO);

    String deleteStudent(Long id);
}