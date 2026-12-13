package com.jobnest.controller;

import com.jobnest.controller.Dtos.CompanyRequest;
import com.jobnest.controller.Dtos.JobRequest;
import com.jobnest.controller.Dtos.StatusRequest;
import com.jobnest.entity.User;
import com.jobnest.service.ApplicationService;
import com.jobnest.service.JobService;
import com.jobnest.service.Mapper;
import com.jobnest.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterController {
    private final RecruiterService recruiter;
    private final JobService jobs;
    private final ApplicationService applications;

    public RecruiterController(RecruiterService recruiter, JobService jobs, ApplicationService applications) {
        this.recruiter = recruiter; this.jobs = jobs; this.applications = applications;
    }

    @GetMapping("/company")
    public Map<String, Object> company(@AuthenticationPrincipal User u) { return recruiter.company(u); }

    @PutMapping("/company")
    public Map<String, Object> updateCompany(@AuthenticationPrincipal User u, @Valid @RequestBody CompanyRequest req) {
        return recruiter.updateCompany(u, req);
    }

    @PostMapping(value = "/company/logo", consumes = "multipart/form-data")
    public Map<String, Object> logo(@AuthenticationPrincipal User u, @RequestPart("file") MultipartFile file) {
        return recruiter.uploadLogo(u, file);
    }

    @GetMapping("/jobs")
    public List<Map<String, Object>> myJobs(@AuthenticationPrincipal User u) { return jobs.recruiterJobs(u); }

    @PostMapping("/jobs")
    public ResponseEntity<Map<String, Object>> create(@AuthenticationPrincipal User u, @Valid @RequestBody JobRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobs.create(u, req));
    }

    @PutMapping("/jobs/{id}")
    public Map<String, Object> update(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody JobRequest req) {
        return jobs.update(u, id, req);
    }

    @DeleteMapping("/jobs/{id}")
    public Map<String, Object> delete(@AuthenticationPrincipal User u, @PathVariable Long id) {
        jobs.delete(u, id);
        return Mapper.m("message", "Job deleted");
    }

    @GetMapping("/applications")
    public List<Map<String, Object>> applications(@AuthenticationPrincipal User u,
                                                  @RequestParam(required = false) Long jobId) {
        return applications.forRecruiter(u, jobId);
    }

    @PutMapping("/applications/{id}/status")
    public Map<String, Object> status(@AuthenticationPrincipal User u, @PathVariable Long id,
                                      @Valid @RequestBody StatusRequest req) {
        return applications.updateStatus(u, id, req.status());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(@AuthenticationPrincipal User u) { return recruiter.stats(u); }
}
