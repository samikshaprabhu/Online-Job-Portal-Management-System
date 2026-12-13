package com.jobnest.controller;

import com.jobnest.controller.Dtos.SeekerProfileRequest;
import com.jobnest.entity.User;
import com.jobnest.service.ApplicationService;
import com.jobnest.service.Mapper;
import com.jobnest.service.SeekerService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seeker")
public class SeekerController {
    private final SeekerService seeker;
    private final ApplicationService applications;

    public SeekerController(SeekerService seeker, ApplicationService applications) {
        this.seeker = seeker; this.applications = applications;
    }

    @GetMapping("/profile")
    public Map<String, Object> profile(@AuthenticationPrincipal User u) { return seeker.getProfile(u); }

    @PutMapping("/profile")
    public Map<String, Object> update(@AuthenticationPrincipal User u, @Valid @RequestBody SeekerProfileRequest req) {
        return seeker.updateProfile(u, req);
    }

    @PostMapping(value = "/resume", consumes = "multipart/form-data")
    public Map<String, Object> resume(@AuthenticationPrincipal User u, @RequestPart("file") MultipartFile file) {
        return seeker.uploadResume(u, file);
    }

    @GetMapping("/applications")
    public List<Map<String, Object>> myApplications(@AuthenticationPrincipal User u) { return applications.forSeeker(u); }

    @GetMapping("/saved")
    public List<Map<String, Object>> saved(@AuthenticationPrincipal User u) { return seeker.savedJobs(u); }

    @PostMapping("/saved/{jobId}")
    public Map<String, Object> save(@AuthenticationPrincipal User u, @PathVariable Long jobId) {
        seeker.save(u, jobId);
        return Mapper.m("message", "Job saved");
    }

    @DeleteMapping("/saved/{jobId}")
    public Map<String, Object> unsave(@AuthenticationPrincipal User u, @PathVariable Long jobId) {
        seeker.unsave(u, jobId);
        return Mapper.m("message", "Job removed from saved");
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(@AuthenticationPrincipal User u) { return seeker.stats(u); }
}
