package com.jobnest.service;

import com.jobnest.entity.*;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AdminService {
    private final UserRepository users;
    private final RecruiterRepository recruiters;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final JobReportRepository reports;
    private final JobSeekerRepository seekers;
    private final NotificationService notifications;

    public AdminService(UserRepository users, RecruiterRepository recruiters, JobRepository jobs,
                        ApplicationRepository applications, JobReportRepository reports,
                        JobSeekerRepository seekers, NotificationService notifications) {
        this.users = users; this.recruiters = recruiters; this.jobs = jobs; this.applications = applications;
        this.reports = reports; this.seekers = seekers; this.notifications = notifications;
    }

    public Map<String, Object> stats() {
        Map<String, Long> jobsByType = new LinkedHashMap<>();
        Map<String, Long> jobsByCategory = new TreeMap<>();
        for (Job j : jobs.findAll()) {
            jobsByType.merge(j.getJobType(), 1L, Long::sum);
            if (j.getCategory() != null && !j.getCategory().isBlank()) jobsByCategory.merge(j.getCategory(), 1L, Long::sum);
        }
        Map<String, Object> appsByStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) appsByStatus.put(s.name(), applications.countByStatus(s));
        Map<String, Long> appsPerMonth = new TreeMap<>();
        for (Application a : applications.findAll())
            appsPerMonth.merge(a.getAppliedAt().getYear() + "-" + String.format("%02d", a.getAppliedAt().getMonthValue()), 1L, Long::sum);
        Map<String, Long> usersPerMonth = new TreeMap<>();
        for (User u : users.findAll())
            usersPerMonth.merge(u.getCreatedAt().getYear() + "-" + String.format("%02d", u.getCreatedAt().getMonthValue()), 1L, Long::sum);

        return Mapper.m(
                "totalUsers", users.count(),
                "totalRecruiters", users.countByRoleName("RECRUITER"),
                "totalSeekers", users.countByRoleName("JOB_SEEKER"),
                "totalJobs", jobs.count(),
                "openJobs", jobs.countByStatus(JobStatus.OPEN),
                "totalApplications", applications.count(),
                "pendingRecruiters", users.countByStatus(UserStatus.PENDING),
                "openReports", reports.countByResolvedFalse(),
                "jobsByType", jobsByType, "jobsByCategory", jobsByCategory,
                "applicationsByStatus", appsByStatus, "applicationsPerMonth", appsPerMonth,
                "usersPerMonth", usersPerMonth);
    }

    public List<Map<String, Object>> users() {
        return users.findAllByOrderByCreatedAtDesc().stream().map(Mapper::user).toList();
    }

    @Transactional
    public Map<String, Object> setUserStatus(User admin, Long id, String status) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (u.getId().equals(admin.getId())) throw ApiException.badRequest("You cannot change your own status");
        if (u.getRole().getName().equals("ADMIN")) throw ApiException.badRequest("Admin accounts cannot be modified here");
        UserStatus st;
        try { st = UserStatus.valueOf(status.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw ApiException.badRequest("Invalid status"); }
        u.setStatus(st);
        users.save(u);
        return Mapper.user(u);
    }

    @Transactional
    public void deleteUser(User admin, Long id) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (u.getId().equals(admin.getId()) || u.getRole().getName().equals("ADMIN"))
            throw ApiException.badRequest("Admin accounts cannot be deleted");
        users.delete(u);
    }

    public List<Map<String, Object>> recruiters() {
        return recruiters.findAll().stream().sorted((a, b) -> b.getUser().getCreatedAt().compareTo(a.getUser().getCreatedAt()))
                .map(r -> {
                    Map<String, Object> m = Mapper.user(r.getUser());
                    m.put("recruiterId", r.getId());
                    m.put("companyName", r.getCompany().getName());
                    m.put("designation", r.getDesignation());
                    m.put("jobs", jobs.countByRecruiterId(r.getId()));
                    return m;
                }).toList();
    }

    @Transactional
    public Map<String, Object> reviewRecruiter(Long userId, boolean approve) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        if (!u.getRole().getName().equals("RECRUITER")) throw ApiException.badRequest("User is not a recruiter");
        u.setStatus(approve ? UserStatus.ACTIVE : UserStatus.BLOCKED);
        users.save(u);
        if (approve) notifications.notify(u, "Your recruiter account has been approved. You can now post jobs!");
        return Mapper.user(u);
    }

    public List<Map<String, Object>> jobs() {
        return jobs.findAllByOrderByCreatedAtDesc().stream()
                .map(j -> Mapper.job(j, applications.countByJobId(j.getId()))).toList();
    }

    @Transactional
    public Map<String, Object> setJobStatus(Long id, String status) {
        Job j = jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job not found"));
        try { j.setStatus(JobStatus.valueOf(status.trim().toUpperCase())); }
        catch (IllegalArgumentException e) { throw ApiException.badRequest("Status must be OPEN or CLOSED"); }
        jobs.save(j);
        return Mapper.job(j, applications.countByJobId(id));
    }

    @Transactional
    public void deleteJob(Long id) {
        Job j = jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job not found"));
        notifications.notify(j.getRecruiter().getUser(), "Your job \"" + j.getTitle() + "\" was removed by the administrator.");
        jobs.delete(j);
    }

    public List<Map<String, Object>> reports() {
        return reports.findAllByOrderByCreatedAtDesc().stream().map(Mapper::report).toList();
    }

    @Transactional
    public Map<String, Object> resolveReport(Long id) {
        JobReport r = reports.findById(id).orElseThrow(() -> ApiException.notFound("Report not found"));
        r.setResolved(true);
        reports.save(r);
        return Mapper.report(r);
    }

    public List<Map<String, Object>> applications() {
        return applications.findAllByOrderByAppliedAtDesc().stream()
                .map(a -> Mapper.application(a, seekers.findByUserId(a.getSeeker().getId()).orElse(null))).toList();
    }
}
