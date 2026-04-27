package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Student;
import com.example.demo.repository.StudentRepository;

@Service
public class StudentService {

    @Autowired
    private StudentRepository repo;

    // ✅ GET ALL
    public List<Student> getAllStudents() {
        return repo.findAll();
    }

    // ✅ SAVE
    public Student saveStudent(Student student) {
        return repo.save(student);
    }

    // ✅ GET BY ID
    public Student getStudentById(Long id) {   // 🔥 Long not int
        return repo.findById(id).orElse(null);
    }

    // ✅ DELETE
    public void deleteStudent(Long id) {       // 🔥 Long not int
        repo.deleteById(id);
    }
}