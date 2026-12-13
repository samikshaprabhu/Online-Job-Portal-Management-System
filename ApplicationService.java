package com.jobnest.service;

import com.jobnest.entity.*;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationService {
    private final ApplicationRepository applications;
    private final JobRepository jobs;
    private final ResumeRepository resumes;
    private final JobSeekerRepository seekers;
    private final RecruiterRepository recruiters;
    private final FileStorageService files;
    private final NotificationService notifications;

    public ApplicationService(ApplicationRepository applications, JobRepository jobs, ResumeRepository resumes,
                              JobSeekerRepository seekers, RecruiterRepository recruiters,
                              FileStorageService files, NotificationService notifications) {
        this.applications = applications; this.jobs = jobs; this.resumes = resumes; this.seekers = seekers;
        this.recruiters = recruiters; this.files = files; this.notifications = notifications;
    }

    @Transactional
    public Map<String, Object> apply(User seeker, Long jobId, String coverLetter, MultipartFile file) {
        Job job = jobs.findById(jobId).orElseThrow(() -> ApiException.notFound("Job not found"));
        if (job.getStatus() != JobStatus.OPEN) throw ApiException.badRequest("This job is closed for applications");
        if (job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now()))
            throw ApiException.badRequest("The application deadline for this job has passed");
        if (applications.existsByJobIdAndSeekerId(jobId, seeker.getId()))
            throw ApiException.conflict("You have already applied for this job");
        if (coverLetter != null && coverLetter.length() > 2000)
            throw ApiException.badRequest("Cover letter must be under 2000 characters");

        Resume resume;
        if (file != null && !file.isEmpty()) {
            resume = saveResume(seeker, file);
        } else {
            resume = resumes.findFirstByUserIdOrderByUploadedAtDesc(seeker.getId())
                    .orElseThrow(() -> ApiException.badRequest("Please upload your resume (PDF) before applying"));
        }
        Application a = new Application();
        a.setJob(job); a.setSeeker(seeker); a.setResume(resume);
        a.setCoverLetter(coverLetter == null || coverLetter.isBlank() ? null : coverLetter.trim());
        a = applications.save(a);

        notifications.notify(job.getRecruiter().getUser(),
                seeker.getName() + " applied for \"" + job.getTitle() + "\".");
        notifications.notify(seeker, "Your application for \"" + job.getTitle() + "\" at "
                + job.getCompany().getName() + " was submitted successfully.");
        return Mapper.application(a, seekers.findByUserId(seeker.getId()).orElse(null));
    }

    @Transactional
    public Resume saveResume(User user, MultipartFile file) {
        String path = files.storeResume(file);
        Resume r = new Resume();
        r.setUser(user);
        r.setFileName(file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename());
        r.setFilePath(path);
        return resumes.save(r);
    }

    public List<Map<String, Object>> forSeeker(User seeker) {
        return applications.findBySeekerIdOrderByAppliedAtDesc(seeker.getId()).stream()
                .map(a -> Mapper.application(a, null)).toList();
    }

    public List<Map<String, Object>> forRecruiter(User user, Long jobId) {
        Recruiter r = recruiters.findByUserId(user.getId()).orElseThrow(() -> ApiException.forbidden("Recruiter not found"));
        List<Application> list;
        if (jobId != null) {
            Job j = jobs.findById(jobId).orElseThrow(() -> ApiException.notFound("Job not found"));
            if (!j.getRecruiter().getId().equals(r.getId())) throw ApiException.forbidden("Not your job");
            list = applications.findByJobIdOrderByAppliedAtDesc(jobId);
        } else {
            list = applications.findByJobRecruiterIdOrderByAppliedAtDesc(r.getId());
        }
        return list.stream().map(a -> Mapper.application(a,
                seekers.findByUserId(a.getSeeker().getId()).orElse(null))).toList();
    }

    @Transactional
    public Map<String, Object> updateStatus(User recruiterUser, Long appId, String status) {
        Application a = applications.findById(appId).orElseThrow(() -> ApiException.notFound("Application not found"));
        if (!a.getJob().getRecruiter().getUser().getId().equals(recruiterUser.getId()))
            throw ApiException.forbidden("You can only update applications for your own jobs");
        ApplicationStatus st;
        try { st = ApplicationStatus.valueOf(status.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw ApiException.badRequest("Invalid status: " + status); }
        a.setStatus(st);
        applications.save(a);
        notifications.notify(a.getSeeker(), "Your application for \"" + a.getJob().getTitle() + "\" at "
                + a.getJob().getCompany().getName() + " is now " + st.name().replace('_', ' ') + ".");
        return Mapper.application(a, seekers.findByUserId(a.getSeeker().getId()).orElse(null));
    }

    /** Checks that the viewer may download the resume and returns it. */
    public Resume resumeForDownload(User viewer, Long resumeId) {
        Resume r = resumes.findById(resumeId).orElseThrow(() -> ApiException.notFound("Resume not found"));
        String role = viewer.getRole().getName();
        boolean ok = role.equals("ADMIN") || r.getUser().getId().equals(viewer.getId())
                || (role.equals("RECRUITER") && applications.existsByResumeIdAndJobRecruiterUserId(resumeId, viewer.getId()));
        if (!ok) throw ApiException.forbidden("You are not allowed to access this resume");
        return r;
    }
}
