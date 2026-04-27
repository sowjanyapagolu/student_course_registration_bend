package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.Admin;
import com.example.demo.entity.Course;
import com.example.demo.repository.AdminRepository;
import com.example.demo.repository.CourseRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private AdminRepository adminRepo;

    @Autowired
    private CourseRepository courseRepo;

    // ================= REGISTER =================
    @PostMapping
    public Map<String, Object> register(@RequestBody Admin admin) {

        Admin saved = adminRepo.save(admin);

        Map<String, Object> res = new HashMap<>();
        res.put("id", saved.getId());
        res.put("name", saved.getName());
        res.put("email", saved.getEmail());

        return res;
    }

    // ================= LOGIN (NO JSON ERROR) =================
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Admin login) {

        Admin admin = adminRepo.findByEmailAndPassword(
                login.getEmail(),
                login.getPassword()
        );

        Map<String, Object> res = new HashMap<>();

        if (admin == null) {
            res.put("success", false);
            res.put("message", "Invalid credentials");
            return res;
        }

        res.put("success", true);
        res.put("id", admin.getId());
        res.put("name", admin.getName());
        res.put("email", admin.getEmail());

        return res;
    }

    // ================= ADD COURSE =================
    @PostMapping("/courses")
    public Course addCourse(@RequestBody Course course, @RequestParam(required = false) Long adminId) {
        Course saved = courseRepo.save(course);

        // Update courses_added in admins table with course NAME
        if (adminId != null) {
            adminRepo.findById(adminId).ifPresent(admin -> {
                String existing = admin.getCoursesAdded();
                String newEntry = saved.getCourseName();
                if (existing == null || existing.isEmpty()) {
                    admin.setCoursesAdded(newEntry);
                } else if (!existing.contains(newEntry)) {
                    admin.setCoursesAdded(existing + "," + newEntry);
                }
                adminRepo.save(admin);
            });
        }

        return saved;
    }

    // ================= GET COURSES BY ADMIN =================
    @GetMapping("/courses/by/{adminId}")
    public Map<String, Object> getCoursesByAdmin(@PathVariable Long adminId) {
        Map<String, Object> res = new HashMap<>();
        adminRepo.findById(adminId).ifPresent(admin -> {
            res.put("coursesAdded", admin.getCoursesAdded());
        });
        return res;
    }
}