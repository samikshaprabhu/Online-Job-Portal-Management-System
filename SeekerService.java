package com.jobnest.service;

import com.jobnest.controller.Dtos.SeekerProfileRequest;
import com.jobnest.entity.*;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class SeekerService {
    private final JobSeekerRepository seekers;
    private final UserRepository users;
    private final ResumeRepository resumes;
    private final SavedJobRepository saved;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final ApplicationService applicationService;

    public SeekerService(JobSeekerRepository seekers, UserRepository users, ResumeRepository resumes,
                         SavedJobRepository saved, JobRepository jobs, ApplicationRepository applications,
                         ApplicationService applicationService) {
        this.seekers = seekers; this.users = users; this.resumes = resumes; this.saved = saved;
        this.jobs = jobs; this.applications = applications; this.applicationService = applicationService;
    }

    private JobSeeker profileOf(User u) {
        return seekers.findByUserId(u.getId()).orElseGet(() -> {
            JobSeeker js = new JobSeeker();
            js.setUser(u);
            return seekers.save(js);
        });
    }

    public Map<String, Object> getProfile(User u) {
        return Mapper.seekerProfile(u, profileOf(u), resumes.findFirstByUserIdOrderByUploadedAtDesc(u.getId()).orElse(null));
    }

    @Transactional
    public Map<String, Object> updateProfile(User u, SeekerProfileRequest req) {
        JobSeeker p = profileOf(u);
        u.setName(req.name().trim());
        u.setPhone(req.phone());
        users.save(u);
        p.setHeadline(req.headline());
        p.setLocation(req.location());
        p.setSkills(req.skills());
        p.setEducation(req.education());
        p.setExperienceYears(req.experienceYears() == null ? 0 : req.experienceYears());
        p.setAbout(req.about());
        seekers.save(p);
        return getProfile(u);
    }

    @Transactional
    public Map<String, Object> uploadResume(User u, MultipartFile file) {
        applicationService.saveResume(u, file);
        return getProfile(u);
    }

    // ---- saved jobs ----
    public List<Map<String, Object>> savedJobs(User u) {
        return saved.findByUserIdOrderBySavedAtDesc(u.getId()).stream()
                .map(s -> Mapper.job(s.getJob(), null)).toList();
    }

    @Transactional
    public void save(User u, Long jobId) {
        if (saved.findByUserIdAndJobId(u.getId(), jobId).isPresent()) return;
        Job j = jobs.findById(jobId).orElseThrow(() -> ApiException.notFound("Job not found"));
        SavedJob s = new SavedJob();
        s.setUser(u); s.setJob(j);
        saved.save(s);
    }

    @Transactional
    public void unsave(User u, Long jobId) {
        saved.findByUserIdAndJobId(u.getId(), jobId).ifPresent(saved::delete);
    }

    public Map<String, Object> stats(User u) {
        Long id = u.getId();
        return Mapper.m("applied", applications.countBySeekerId(id),
                "shortlisted", applications.countBySeekerIdAndStatus(id, ApplicationStatus.SHORTLISTED),
                "rejected", applications.countBySeekerIdAndStatus(id, ApplicationStatus.REJECTED),
                "underReview", applications.countBySeekerIdAndStatus(id, ApplicationStatus.UNDER_REVIEW),
                "hired", applications.countBySeekerIdAndStatus(id, ApplicationStatus.HIRED),
                "saved", saved.countByUserId(id),
                "hasResume", resumes.findFirstByUserIdOrderByUploadedAtDesc(id).isPresent());
    }
}
