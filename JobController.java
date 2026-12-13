package com.jobnest.controller;

import com.jobnest.controller.Dtos.ReportRequest;
import com.jobnest.entity.User;
import com.jobnest.service.ApplicationService;
import com.jobnest.service.JobService;
import com.jobnest.service.Mapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class JobController {
    private final JobService jobs;
    private final ApplicationService applications;

    public JobController(JobService jobs, ApplicationService applications) {
        this.jobs = jobs; this.applications = applications;
    }

    @GetMapping("/jobs")
    public List<Map<String, Object>> search(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String location,
                                            @RequestParam(required = false) String type,
                                            @RequestParam(required = false) String experience,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(required = false) Integer minSalary,
                                            @RequestParam(required = false) String sort) {
        return jobs.search(keyword, location, type, experience, category, minSalary, sort);
    }

    @GetMapping("/jobs/{id}")
    public Map<String, Object> get(@PathVariable Long id, @AuthenticationPrincipal User viewer) {
        return jobs.get(id, viewer);
    }

    @GetMapping("/public/stats")
    public Map<String, Object> publicStats() { return jobs.publicStats(); }

    @PostMapping(value = "/jobs/{id}/apply", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> apply(@PathVariable Long id,
                                                     @RequestParam(required = false) String coverLetter,
                                                     @RequestPart(value = "resume", required = false) MultipartFile resume,
                                                     @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applications.apply(user, id, coverLetter, resume));
    }

    @PostMapping("/jobs/{id}/report")
    public Map<String, Object> report(@PathVariable Long id, @Valid @RequestBody ReportRequest req,
                                      @AuthenticationPrincipal User user) {
        jobs.report(user, id, req.reason());
        return Mapper.m("message", "Thank you. The job has been reported to the administrator.");
    }
}
