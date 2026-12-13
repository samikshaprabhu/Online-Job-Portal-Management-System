package com.jobnest.service;

import com.jobnest.controller.Dtos.JobRequest;
import com.jobnest.entity.*;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class JobService {
    private final JobRepository jobs;
    private final RecruiterRepository recruiters;
    private final ApplicationRepository applications;
    private final SavedJobRepository saved;
    private final JobReportRepository reports;
    private final NotificationService notifications;
    private final CompanyRepository companies;
    private final UserRepository users;
    private final JobSeekerRepository seekers;

    public JobService(JobRepository jobs, RecruiterRepository recruiters, ApplicationRepository applications,
                      SavedJobRepository saved, JobReportRepository reports, NotificationService notifications,
                      CompanyRepository companies, UserRepository users, JobSeekerRepository seekers) {
        this.jobs = jobs; this.recruiters = recruiters; this.applications = applications; this.saved = saved;
        this.reports = reports; this.notifications = notifications; this.companies = companies;
        this.users = users; this.seekers = seekers;
    }

    private static boolean has(String s) { return s != null && !s.isBlank(); }
    private static String lc(String s) { return s == null ? "" : s.toLowerCase(); }

    // ---------- public search ----------
    public List<Map<String, Object>> search(String keyword, String location, String type, String experience,
                                            String category, Integer minSalary, String sort) {
        LocalDate today = LocalDate.now();
        List<Job> list = new ArrayList<>(jobs.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN));
        list.removeIf(j -> j.getDeadline() != null && j.getDeadline().isBefore(today));
        list.removeIf(j -> j.getRecruiter().getUser().getStatus() != UserStatus.ACTIVE);
        if (has(keyword)) {
            String k = keyword.toLowerCase().trim();
            list.removeIf(j -> !(lc(j.getTitle()).contains(k) || lc(j.getSkills()).contains(k)
                    || lc(j.getCompany().getName()).contains(k) || lc(j.getCategory()).contains(k)
                    || lc(j.getDescription()).contains(k)));
        }
        if (has(location)) { String l = location.toLowerCase().trim(); list.removeIf(j -> !lc(j.getLocation()).contains(l)); }
        if (has(type)) list.removeIf(j -> !j.getJobType().equalsIgnoreCase(type));
        if (has(experience)) list.removeIf(j -> j.getExperienceLevel() == null || !j.getExperienceLevel().equalsIgnoreCase(experience));
        if (has(category)) list.removeIf(j -> j.getCategory() == null || !j.getCategory().equalsIgnoreCase(category));
        if (minSalary != null) list.removeIf(j -> j.getSalaryMax() == null || j.getSalaryMax() < minSalary);
        if ("salary".equalsIgnoreCase(sort))
            list.sort(Comparator.comparing((Job j) -> j.getSalaryMax() == null ? 0 : j.getSalaryMax()).reversed());
        return list.stream().map(j -> Mapper.job(j, null)).toList();
    }

    public Map<String, Object> publicStats() {
        long openJobs = jobs.countByStatus(JobStatus.OPEN);
        return Mapper.m("jobs", openJobs, "companies", companies.count(),
                "seekers", users.countByRoleName("JOB_SEEKER"), "applications", applications.count());
    }

    public Map<String, Object> get(Long id, User viewer) {
        Job j = find(id);
        Map<String, Object> map = Mapper.job(j, null);
        if (viewer != null && "JOB_SEEKER".equals(viewer.getRole().getName())) {
            map.put("saved", saved.findByUserIdAndJobId(viewer.getId(), id).isPresent());
            map.put("applied", applications.existsByJobIdAndSeekerId(id, viewer.getId()));
        }
        return map;
    }

    public Job find(Long id) {
        return jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job not found"));
    }

    // ---------- recruiter CRUD ----------
    private Recruiter recruiterOf(User u) {
        return recruiters.findByUserId(u.getId()).orElseThrow(() -> ApiException.forbidden("Recruiter profile not found"));
    }

    public List<Map<String, Object>> recruiterJobs(User u) {
        Recruiter r = recruiterOf(u);
        return jobs.findByRecruiterIdOrderByCreatedAtDesc(r.getId()).stream()
                .map(j -> Mapper.job(j, applications.countByJobId(j.getId()))).toList();
    }

    private void apply(Job j, JobRequest req) {
        if (req.salaryMin() != null && req.salaryMax() != null && req.salaryMin() > req.salaryMax())
            throw ApiException.badRequest("Minimum salary cannot be greater than maximum salary");
        j.setTitle(req.title().trim());
        j.setDescription(req.description().trim());
        j.setLocation(req.location().trim());
        j.setJobType(req.jobType());
        j.setExperienceLevel(req.experienceLevel());
        j.setCategory(req.category());
        j.setSalaryMin(req.salaryMin());
        j.setSalaryMax(req.salaryMax());
        j.setSkills(req.skills());
        j.setOpenings(req.openings() == null ? 1 : req.openings());
        j.setDeadline(req.deadline());
        if (req.status() != null && !req.status().isBlank()) {
            try { j.setStatus(JobStatus.valueOf(req.status().toUpperCase())); }
            catch (IllegalArgumentException e) { throw ApiException.badRequest("Status must be OPEN or CLOSED"); }
        }
    }

    @Transactional
    public Map<String, Object> create(User u, JobRequest req) {
        Recruiter r = recruiterOf(u);
        Job j = new Job();
        j.setRecruiter(r);
        j.setCompany(r.getCompany());
        apply(j, req);
        return Mapper.job(jobs.save(j), 0L);
    }

    @Transactional
    public Map<String, Object> update(User u, Long id, JobRequest req) {
        Job j = owned(u, id);
        apply(j, req);
        return Mapper.job(jobs.save(j), applications.countByJobId(id));
    }

    @Transactional
    public void delete(User u, Long id) {
        jobs.delete(owned(u, id));
    }

    private Job owned(User u, Long id) {
        Job j = find(id);
        if (!j.getRecruiter().getUser().getId().equals(u.getId()))
            throw ApiException.forbidden("You can only manage your own jobs");
        return j;
    }

    // ---------- seeker interactions ----------
    @Transactional
    public void report(User u, Long jobId, String reason) {
        Job j = find(jobId);
        if (reports.existsByJobIdAndReporterId(jobId, u.getId()))
            throw ApiException.conflict("You have already reported this job");
        JobReport r = new JobReport();
        r.setJob(j); r.setReporter(u); r.setReason(reason.trim());
        reports.save(r);
        notifications.notifyAdmins("Job reported: \"" + j.getTitle() + "\" at " + j.getCompany().getName());
    }
}
