package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.*;
import com.example.demo.repository.*;

import java.util.*;

@RestController
@RequestMapping("/students")
@CrossOrigin
public class StudentController {

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private EnrollmentRepository enrollRepo;

    // ✅ REGISTER
    @PostMapping
    public Student register(@RequestBody Student student) {
        return studentRepo.save(student);
    }

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Student login) {
        Student found = studentRepo.findAll().stream()
                .filter(s -> s.getEmail().equals(login.getEmail())
                        && s.getPassword().equals(login.getPassword()))
                .findFirst()
                .orElse(null);

        if (found == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Invalid credentials"));
        }
        return ResponseEntity.ok(found);
    }

    // ✅ 🔥 THIS FIXES YOUR ERROR
    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepo.findAll();
    }

    // ✅ GET STUDENT DETAILS + COURSES
    @GetMapping("/{id}")
    public Map<String, Object> getStudent(@PathVariable Long id) {

        Student student = studentRepo.findById(id).orElseThrow();
        List<Enrollment> enrollments = enrollRepo.findByStudentId(id);

        Map<String, Object> map = new HashMap<>();
        map.put("student", student);
        map.put("enrollments", enrollments);

        return map;
    }
}