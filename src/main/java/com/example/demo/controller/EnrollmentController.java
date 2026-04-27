package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.*;
import com.example.demo.repository.*;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/enrollments")
@CrossOrigin
public class EnrollmentController {

    @Autowired
    private EnrollmentRepository enrollRepo;

    @Autowired
    private StudentRepository studentRepo;

    @Autowired
    private CourseRepository courseRepo;

    // ✅ ENROLL
    @PostMapping("/enroll")
    public Enrollment enroll(@RequestParam Long studentId, @RequestParam Long courseId) {

        Student student = studentRepo.findById(studentId).orElseThrow();
        Course course = courseRepo.findById(courseId).orElseThrow();

        Enrollment existing = enrollRepo.findByStudentIdAndCourseId(studentId, courseId);

        if (existing != null) {
            existing.setStatus("ENROLLED");
            enrollRepo.save(existing);
        } else {
            Enrollment e = new Enrollment();
            e.setStudent(student);
            e.setCourse(course);
            e.setStatus("ENROLLED");
            e.setCourseName(course.getCourseName());
            e.setCourseCode(course.getCode());
            e.setCredits(course.getCredits());
            enrollRepo.save(e);
        }

        // Update courses_selected in students table
        updateCoursesSelected(student, course, true);

        return enrollRepo.findByStudentIdAndCourseId(studentId, courseId);
    }

    // ✅ UNENROLL
    @PutMapping("/remove")
    public Enrollment remove(@RequestParam Long studentId, @RequestParam Long courseId) {

        Enrollment e = enrollRepo.findByStudentIdAndCourseId(studentId, courseId);
        if (e == null) throw new RuntimeException("Enrollment not found");

        e.setStatus("UNENROLLED");
        enrollRepo.save(e);

        Student student = studentRepo.findById(studentId).orElseThrow();
        Course course = courseRepo.findById(courseId).orElseThrow();
        updateCoursesSelected(student, course, false);

        return e;
    }

    // ✅ GET STUDENT COURSES
    @GetMapping("/student/{id}")
    public List<Enrollment> getStudentCourses(@PathVariable Long id) {
        return enrollRepo.findByStudentId(id);
    }

    // ================= HELPER =================
    private void updateCoursesSelected(Student student, Course course, boolean add) {
        String existing = student.getCoursesSelected();
        List<String> entries = new ArrayList<>();
        if (existing != null && !existing.isEmpty()) {
            entries = new ArrayList<>(Arrays.asList(existing.split(",")));
        }
        // Remove any existing entry for this course
        entries.removeIf(e -> e.startsWith(course.getCourseName() + ":"));
        // Add new entry
        if (add) {
            entries.add(course.getCourseName() + ":ENROLLED");
        } else {
            entries.add(course.getCourseName() + ":UNENROLLED");
        }
        student.setCoursesSelected(String.join(",", entries));
        studentRepo.save(student);
    }
}