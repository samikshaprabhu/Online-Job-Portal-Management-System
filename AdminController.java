package com.jobnest.controller;

import com.jobnest.controller.Dtos.StatusRequest;
import com.jobnest.entity.User;
import com.jobnest.service.AdminService;
import com.jobnest.service.Mapper;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService admin;
    public AdminController(AdminService admin) { this.admin = admin; }

    @GetMapping("/stats")
    public Map<String, Object> stats() { return admin.stats(); }

    @GetMapping("/users")
    public List<Map<String, Object>> users() { return admin.users(); }

    @PutMapping("/users/{id}/status")
    public Map<String, Object> userStatus(@AuthenticationPrincipal User me, @PathVariable Long id,
                                          @Valid @RequestBody StatusRequest req) {
        return admin.setUserStatus(me, id, req.status());
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@AuthenticationPrincipal User me, @PathVariable Long id) {
        admin.deleteUser(me, id);
        return Mapper.m("message", "User deleted");
    }

    @GetMapping("/recruiters")
    public List<Map<String, Object>> recruiters() { return admin.recruiters(); }

    @PutMapping("/recruiters/{userId}/approve")
    public Map<String, Object> approve(@PathVariable Long userId) { return admin.reviewRecruiter(userId, true); }

    @PutMapping("/recruiters/{userId}/reject")
    public Map<String, Object> reject(@PathVariable Long userId) { return admin.reviewRecruiter(userId, false); }

    @GetMapping("/jobs")
    public List<Map<String, Object>> jobs() { return admin.jobs(); }

    @PutMapping("/jobs/{id}/status")
    public Map<String, Object> jobStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return admin.setJobStatus(id, req.status());
    }

    @DeleteMapping("/jobs/{id}")
    public Map<String, Object> deleteJob(@PathVariable Long id) {
        admin.deleteJob(id);
        return Mapper.m("message", "Job deleted");
    }

    @GetMapping("/reports")
    public List<Map<String, Object>> reports() { return admin.reports(); }

    @PutMapping("/reports/{id}/resolve")
    public Map<String, Object> resolve(@PathVariable Long id) { return admin.resolveReport(id); }

    @GetMapping("/applications")
    public List<Map<String, Object>> applications() { return admin.applications(); }
}
