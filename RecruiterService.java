package com.jobnest.service;

import com.jobnest.controller.Dtos.CompanyRequest;
import com.jobnest.entity.*;
import com.jobnest.exception.ApiException;
import com.jobnest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class RecruiterService {
    private final RecruiterRepository recruiters;
    private final CompanyRepository companies;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final FileStorageService files;

    public RecruiterService(RecruiterRepository recruiters, CompanyRepository companies, JobRepository jobs,
                            ApplicationRepository applications, FileStorageService files) {
        this.recruiters = recruiters; this.companies = companies; this.jobs = jobs;
        this.applications = applications; this.files = files;
    }

    private Recruiter of(User u) {
        return recruiters.findByUserId(u.getId()).orElseThrow(() -> ApiException.forbidden("Recruiter profile not found"));
    }

    public Map<String, Object> company(User u) {
        Recruiter r = of(u);
        Map<String, Object> m = Mapper.company(r.getCompany());
        m.put("designation", r.getDesignation());
        return m;
    }

    @Transactional
    public Map<String, Object> updateCompany(User u, CompanyRequest req) {
        Recruiter r = of(u);
        Company c = r.getCompany();
        c.setName(req.name().trim());
        c.setWebsite(req.website());
        c.setIndustry(req.industry());
        c.setLocation(req.location());
        c.setCompanySize(req.companySize());
        c.setDescription(req.description());
        companies.save(c);
        r.setDesignation(req.designation());
        recruiters.save(r);
        return company(u);
    }

    @Transactional
    public Map<String, Object> uploadLogo(User u, MultipartFile file) {
        Recruiter r = of(u);
        Company c = r.getCompany();
        c.setLogoPath(files.storeLogo(file));
        companies.save(c);
        return company(u);
    }

    public Map<String, Object> stats(User u) {
        Recruiter r = of(u);
        Long id = r.getId();
        Map<String, Object> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values())
            byStatus.put(s.name(), applications.countByJobRecruiterIdAndStatus(id, s));
        List<Map<String, Object>> perJob = new ArrayList<>();
        for (Job j : jobs.findByRecruiterIdOrderByCreatedAtDesc(id))
            perJob.add(Mapper.m("title", j.getTitle(), "applicants", applications.countByJobId(j.getId())));
        Map<String, Long> perMonth = new TreeMap<>();
        for (Application a : applications.findByJobRecruiterIdOrderByAppliedAtDesc(id))
            perMonth.merge(a.getAppliedAt().getYear() + "-" + String.format("%02d", a.getAppliedAt().getMonthValue()), 1L, Long::sum);
        return Mapper.m("totalJobs", jobs.countByRecruiterId(id),
                "openJobs", jobs.countByRecruiterIdAndStatus(id, JobStatus.OPEN),
                "totalApplications", applications.countByJobRecruiterId(id),
                "shortlisted", byStatus.get("SHORTLISTED"), "rejected", byStatus.get("REJECTED"),
                "byStatus", byStatus, "perJob", perJob, "perMonth", perMonth);
    }
}
