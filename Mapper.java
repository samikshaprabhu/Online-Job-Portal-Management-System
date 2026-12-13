package com.jobnest.service;

import com.jobnest.entity.*;

import java.util.LinkedHashMap;
import java.util.Map;

/** Converts entities to JSON-friendly maps so passwords / lazy relations are never exposed. */
public final class Mapper {
    private Mapper() {}

    public static Map<String, Object> m(Object... kv) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) map.put((String) kv[i], kv[i + 1]);
        return map;
    }

    public static Map<String, Object> user(User u) {
        return m("id", u.getId(), "name", u.getName(), "email", u.getEmail(), "phone", u.getPhone(),
                "role", u.getRole().getName(), "status", u.getStatus().name(), "createdAt", u.getCreatedAt());
    }

    public static String logoUrl(Company c) {
        return c.getLogoPath() == null ? null : "/api/files/" + c.getLogoPath();
    }

    public static Map<String, Object> company(Company c) {
        return m("id", c.getId(), "name", c.getName(), "website", c.getWebsite(), "industry", c.getIndustry(),
                "location", c.getLocation(), "companySize", c.getCompanySize(), "description", c.getDescription(),
                "logoUrl", logoUrl(c));
    }

    public static Map<String, Object> job(Job j, Long applicants) {
        Map<String, Object> map = m("id", j.getId(), "title", j.getTitle(), "description", j.getDescription(),
                "location", j.getLocation(), "jobType", j.getJobType(), "experienceLevel", j.getExperienceLevel(),
                "category", j.getCategory(), "salaryMin", j.getSalaryMin(), "salaryMax", j.getSalaryMax(),
                "skills", j.getSkills(), "openings", j.getOpenings(), "deadline", j.getDeadline(),
                "status", j.getStatus().name(), "createdAt", j.getCreatedAt(),
                "companyId", j.getCompany().getId(), "companyName", j.getCompany().getName(),
                "companyLogoUrl", logoUrl(j.getCompany()), "companyIndustry", j.getCompany().getIndustry(),
                "companyWebsite", j.getCompany().getWebsite(), "companyDescription", j.getCompany().getDescription());
        if (applicants != null) map.put("applicants", applicants);
        return map;
    }

    public static Map<String, Object> seekerProfile(User u, JobSeeker p, Resume r) {
        return m("userId", u.getId(), "name", u.getName(), "email", u.getEmail(), "phone", u.getPhone(),
                "headline", p == null ? null : p.getHeadline(), "location", p == null ? null : p.getLocation(),
                "skills", p == null ? null : p.getSkills(), "education", p == null ? null : p.getEducation(),
                "experienceYears", (p == null || p.getExperienceYears() == null) ? Integer.valueOf(0) : p.getExperienceYears(), "about", p == null ? null : p.getAbout(),
                "resumeId", r == null ? null : r.getId(), "resumeName", r == null ? null : r.getFileName(),
                "resumeUploadedAt", r == null ? null : r.getUploadedAt());
    }

    public static Map<String, Object> application(Application a, JobSeeker p) {
        Job j = a.getJob();
        return m("id", a.getId(), "status", a.getStatus().name(), "appliedAt", a.getAppliedAt(),
                "coverLetter", a.getCoverLetter(),
                "jobId", j.getId(), "jobTitle", j.getTitle(), "companyName", j.getCompany().getName(),
                "companyLogoUrl", logoUrl(j.getCompany()), "location", j.getLocation(), "jobType", j.getJobType(),
                "seekerId", a.getSeeker().getId(), "seekerName", a.getSeeker().getName(),
                "seekerEmail", a.getSeeker().getEmail(), "seekerPhone", a.getSeeker().getPhone(),
                "headline", p == null ? null : p.getHeadline(), "skills", p == null ? null : p.getSkills(),
                "education", p == null ? null : p.getEducation(),
                "experienceYears", (p == null || p.getExperienceYears() == null) ? Integer.valueOf(0) : p.getExperienceYears(),
                "resumeId", a.getResume().getId(), "resumeName", a.getResume().getFileName());
    }

    public static Map<String, Object> notification(Notification n) {
        return m("id", n.getId(), "message", n.getMessage(), "read", n.isRead(), "createdAt", n.getCreatedAt());
    }

    public static Map<String, Object> report(JobReport r) {
        return m("id", r.getId(), "reason", r.getReason(), "resolved", r.isResolved(), "createdAt", r.getCreatedAt(),
                "jobId", r.getJob().getId(), "jobTitle", r.getJob().getTitle(),
                "companyName", r.getJob().getCompany().getName(), "jobStatus", r.getJob().getStatus().name(),
                "reporterName", r.getReporter().getName(), "reporterEmail", r.getReporter().getEmail());
    }
}
