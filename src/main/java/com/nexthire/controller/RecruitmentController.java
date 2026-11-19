package com.nexthire.controller;

import com.nexthire.entity.*;
import com.nexthire.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@Transactional
public class RecruitmentController {

    private final CompanyRepository companies;
    private final JobRepository jobs;
    private final CandidateRepository candidates;
    private final RecruitmentApplicationRepository applications;
    private final UserRepository users;
    private final InterviewRepository interviews;

    public RecruitmentController(
            CompanyRepository companies,
            JobRepository jobs,
            CandidateRepository candidates,
            RecruitmentApplicationRepository applications,
            UserRepository users,
            InterviewRepository interviews
    ) {
        this.companies = companies;
        this.jobs = jobs;
        this.candidates = candidates;
        this.applications = applications;
        this.users = users;
        this.interviews = interviews;
    }

    // =========================
    // DASHBOARD
    // =========================

    @GetMapping("/dashboard/summary")
    public Map<String, Object> dashboard(HttpServletRequest request) {
        Long uid = userId(request);

        return Map.of(
                "totalJobs", jobs.countByCreatedById(uid),
                "activeJobs", jobs.countByCreatedByIdAndStatus(uid, "PUBLISHED"),
                "totalApplications", applications.countByJobCreatedById(uid),
                "inReview",
                applications.countByJobCreatedByIdAndStatus(uid, "SCREENING")
                        + applications.countByJobCreatedByIdAndStatus(uid, "INTERVIEW"),
                "accepted", applications.countByJobCreatedByIdAndStatus(uid, "ACCEPTED")
        );
    }

    // =========================
    // COMPANIES
    // =========================

    @GetMapping("/companies")
    public List<Map<String, Object>> listCompanies(HttpServletRequest req) {
        return companies.findAllByCreatedByIdOrderByNameAsc(userId(req))
                .stream()
                .map(this::companyView)
                .toList();
    }

    @PostMapping("/companies")
    public ResponseEntity<?> createCompany(
            @Valid @RequestBody CompanyRequest body,
            HttpServletRequest req
    ) {
        Company company = new Company();

        company.setCreatedBy(currentUser(req));
        applyCompany(company, body);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(companyView(companies.save(company)));
    }

    @PutMapping("/companies/{id}")
    public Map<String, Object> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest body,
            HttpServletRequest req
    ) {
        Company company = ownedCompany(id, userId(req));

        applyCompany(company, body);

        return companyView(companies.save(company));
    }

    @DeleteMapping("/companies/{id}")
    public Map<String, String> deleteCompany(
            @PathVariable Long id,
            HttpServletRequest req
    ) {
        Long uid = userId(req);
        Company company = ownedCompany(id, uid);

        if (jobs.existsByCompanyIdAndCreatedById(id, uid)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Perusahaan tidak dapat dihapus karena masih memiliki lowongan"
            );
        }

        companies.delete(company);

        return Map.of("message", "Perusahaan berhasil dihapus");
    }

    // =========================
    // JOBS
    // =========================

    @GetMapping("/jobs")
    public List<Map<String, Object>> listJobs(HttpServletRequest req) {
        return jobs.findAllByCreatedByIdOrderByCreatedAtDesc(userId(req))
                .stream()
                .map(this::jobView)
                .toList();
    }

    @GetMapping("/jobs/{id}")
    public Map<String, Object> getJob(
            @PathVariable Long id,
            HttpServletRequest req
    ) {
        return jobView(ownedJob(id, userId(req)));
    }

    @PostMapping("/jobs")
    public ResponseEntity<?> createJob(
            @Valid @RequestBody JobRequest body,
            HttpServletRequest req
    ) {
        Long uid = userId(req);

        Company company = ownedCompany(body.companyId(), uid);

        Job job = new Job();
        job.setCompany(company);
        job.setCreatedBy(currentUser(req));

        applyJob(job, body);

        Job savedJob = jobs.save(job);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobView(savedJob));
    }

    @PutMapping("/jobs/{id}")
    public Map<String, Object> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest body,
            HttpServletRequest req
    ) {
        Long uid = userId(req);

        Job job = ownedJob(id, uid);
        Company company = ownedCompany(body.companyId(), uid);

        job.setCompany(company);
        applyJob(job, body);

        return jobView(jobs.save(job));
    }

    @DeleteMapping("/jobs/{id}")
    public Map<String, String> deleteJob(
            @PathVariable Long id,
            HttpServletRequest req
    ) {
        jobs.delete(ownedJob(id, userId(req)));

        return Map.of("message", "Lowongan berhasil dihapus");
    }

    // =========================
    // CANDIDATES
    // =========================

    @GetMapping("/candidates")
    public List<Map<String, Object>> listCandidates() {
        return candidates.findAll()
                .stream()
                .map(this::candidateView)
                .toList();
    }

    @PostMapping("/candidates")
    public ResponseEntity<?> createCandidate(
            @Valid @RequestBody CandidateRequest body
    ) {
        if (candidates.findByEmailIgnoreCase(body.email().trim()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email kandidat sudah terdaftar"
            );
        }

        Candidate candidate = new Candidate();
        applyCandidate(candidate, body);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(candidateView(candidates.save(candidate)));
    }

    @PutMapping("/candidates/{id}")
    public Map<String, Object> updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CandidateRequest body
    ) {
        Candidate candidate = candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kandidat tidak ditemukan"
                ));

        candidates.findByEmailIgnoreCase(body.email().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Email sudah digunakan kandidat lain"
                    );
                });

        applyCandidate(candidate, body);

        return candidateView(candidates.save(candidate));
    }

    @DeleteMapping("/candidates/{id}")
    public Map<String, String> deleteCandidate(@PathVariable Long id) {
        Candidate candidate = candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kandidat tidak ditemukan"
                ));

        if (applications.existsByCandidateId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kandidat masih memiliki lamaran dan tidak dapat dihapus"
            );
        }

        candidates.delete(candidate);

        return Map.of("message", "Kandidat berhasil dihapus");
    }

    // =========================
    // RECRUITMENT APPLICATIONS
    // =========================

    @PostMapping("/recruitment-applications")
    public ResponseEntity<?> createRecruitmentApplication(
            @Valid @RequestBody RecruitmentApplicationRequest body,
            HttpServletRequest req
    ) {
        Job job = ownedJob(body.jobId(), userId(req));

        Candidate candidate = candidates.findById(body.candidateId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kandidat tidak ditemukan"
                ));

        RecruitmentApplication application = new RecruitmentApplication();

        application.setJob(job);
        application.setCandidate(candidate);
        application.setStatus("APPLIED");
        application.setCoverLetter(body.coverLetter());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationView(applications.save(application)));
    }

    @GetMapping("/recruitment-applications")
    public List<Map<String, Object>> listApplications(HttpServletRequest req) {
        return applications.findAllByJobCreatedByIdOrderByAppliedAtDesc(userId(req))
                .stream()
                .map(this::applicationView)
                .toList();
    }

    @PatchMapping("/recruitment-applications/{id}/status")
    public Map<String, Object> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest body,
            HttpServletRequest req
    ) {
        RecruitmentApplication application = applications.findById(id)
                .filter(item -> item.getJob().getCreatedBy().getId().equals(userId(req)))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lamaran tidak ditemukan"
                ));

        Set<String> allowed = Set.of(
                "APPLIED",
                "SCREENING",
                "INTERVIEW",
                "ACCEPTED",
                "REJECTED"
        );

        String status = body.status().trim().toUpperCase();

        if (!allowed.contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status tidak valid"
            );
        }

        application.setStatus(status);

        if (body.hrNotes() != null) {
            application.setHrNotes(body.hrNotes());
        }

        return applicationView(applications.save(application));
    }

    // =========================
    // INTERVIEWS
    // =========================

    @GetMapping("/interviews")
    public List<Map<String, Object>> listInterviews(HttpServletRequest req) {
        return interviews.findAllByApplicationJobCreatedByIdOrderByScheduledAtAsc(userId(req))
                .stream()
                .map(this::interviewView)
                .toList();
    }

    @PostMapping("/interviews")
    public ResponseEntity<?> createInterview(
            @Valid @RequestBody InterviewRequest body,
            HttpServletRequest req
    ) {
        RecruitmentApplication application = applications.findById(body.applicationId())
                .filter(item -> item.getJob().getCreatedBy().getId().equals(userId(req)))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lamaran tidak ditemukan"
                ));

        Interview interview = new Interview();

        interview.setApplication(application);
        interview.setScheduledAt(body.scheduledAt());
        interview.setInterviewType(body.interviewType().trim().toUpperCase());
        interview.setMeetingLink(body.meetingLink());
        interview.setNotes(body.notes());

        application.setStatus("INTERVIEW");
        applications.save(application);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(interviewView(interviews.save(interview)));
    }

    @PatchMapping("/interviews/{id}/status")
    public Map<String, Object> updateInterviewStatus(
            @PathVariable Long id,
            @Valid @RequestBody InterviewStatusRequest body,
            HttpServletRequest req
    ) {
        Interview interview = interviews.findById(id)
                .filter(item -> item.getApplication().getJob().getCreatedBy().getId()
                        .equals(userId(req)))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Interview tidak ditemukan"
                ));

        String status = body.status().trim().toUpperCase();

        if (!Set.of("SCHEDULED", "COMPLETED", "CANCELLED").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status interview tidak valid"
            );
        }

        interview.setStatus(status);

        if (body.notes() != null) {
            interview.setNotes(body.notes());
        }

        return interviewView(interviews.save(interview));
    }

    // =========================
    // HELPER METHODS
    // =========================

    private void applyCompany(Company company, CompanyRequest body) {
        company.setName(body.name().trim());
        company.setIndustry(body.industry());
        company.setWebsite(body.website());
        company.setLocation(body.location());
        company.setDescription(body.description());
    }

    private void applyJob(Job job, JobRequest body) {
        String status = body.status() == null
                ? "DRAFT"
                : body.status().trim().toUpperCase();

        if (!Set.of("DRAFT", "PUBLISHED", "CLOSED").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status lowongan tidak valid"
            );
        }

        job.setTitle(body.title().trim());
        job.setEmploymentType(body.employmentType().trim().toUpperCase());
        job.setLocation(body.location());
        job.setDescription(body.description());
        job.setRequirements(body.requirements());
        job.setDeadline(body.deadline());
        job.setStatus(status);
    }

    private void applyCandidate(Candidate candidate, CandidateRequest body) {
        candidate.setFullName(body.fullName().trim());
        candidate.setEmail(body.email().trim().toLowerCase());
        candidate.setPhone(body.phone());
        candidate.setResumeUrl(body.resumeUrl());
        candidate.setEducation(body.education());
        candidate.setNotes(body.notes());
    }

    private Company ownedCompany(Long id, Long uid) {
        return companies.findById(id)
                .filter(company -> company.getCreatedBy().getId().equals(uid))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perusahaan tidak ditemukan"
                ));
    }

    private Job ownedJob(Long id, Long uid) {
        return jobs.findById(id)
                .filter(job -> job.getCreatedBy().getId().equals(uid))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lowongan tidak ditemukan"
                ));
    }

    private Long userId(HttpServletRequest request) {
        Object value = request.getAttribute("userId");

        if (value == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return (Long) value;
    }

    private User currentUser(HttpServletRequest request) {
        return users.findById(userId(request))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED
                ));
    }

    // =========================
    // RESPONSE VIEW METHODS
    // =========================

    private Map<String, Object> companyView(Company company) {
        return Map.of(
                "id", company.getId(),
                "name", company.getName(),
                "industry", n(company.getIndustry()),
                "website", n(company.getWebsite()),
                "location", n(company.getLocation()),
                "description", n(company.getDescription())
        );
    }

    private Map<String, Object> jobView(Job job) {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("id", job.getId());
        result.put("companyId", job.getCompany().getId());
        result.put("companyName", job.getCompany().getName());
        result.put("title", job.getTitle());
        result.put("employmentType", job.getEmploymentType());
        result.put("location", n(job.getLocation()));
        result.put("status", job.getStatus());
        result.put("description", n(job.getDescription()));
        result.put("requirements", n(job.getRequirements()));
        result.put("deadline", job.getDeadline() == null
                ? ""
                : job.getDeadline().toString());
        result.put("createdAt", job.getCreatedAt() == null
                ? ""
                : job.getCreatedAt().toString());

        return result;
    }

    private Map<String, Object> candidateView(Candidate candidate) {
        return Map.of(
                "id", candidate.getId(),
                "fullName", candidate.getFullName(),
                "email", candidate.getEmail(),
                "phone", n(candidate.getPhone()),
                "resumeUrl", n(candidate.getResumeUrl()),
                "education", n(candidate.getEducation()),
                "notes", n(candidate.getNotes())
        );
    }

    private Map<String, Object> applicationView(RecruitmentApplication application) {
        return Map.of(
                "id", application.getId(),
                "jobId", application.getJob().getId(),
                "jobTitle", application.getJob().getTitle(),
                "candidateId", application.getCandidate().getId(),
                "candidateName", application.getCandidate().getFullName(),
                "candidateEmail", application.getCandidate().getEmail(),
                "status", application.getStatus(),
                "coverLetter", n(application.getCoverLetter()),
                "hrNotes", n(application.getHrNotes()),
                "appliedAt", application.getAppliedAt().toString()
        );
    }

    private Map<String, Object> interviewView(Interview interview) {
        return Map.of(
                "id", interview.getId(),
                "applicationId", interview.getApplication().getId(),
                "candidateName", interview.getApplication().getCandidate().getFullName(),
                "jobTitle", interview.getApplication().getJob().getTitle(),
                "scheduledAt", interview.getScheduledAt().toString(),
                "interviewType", interview.getInterviewType(),
                "status", interview.getStatus(),
                "meetingLink", n(interview.getMeetingLink()),
                "notes", n(interview.getNotes())
        );
    }

    private String n(String value) {
        return value == null ? "" : value;
    }

    // =========================
    // REQUEST DTOs
    // =========================

    public record CompanyRequest(
            @NotBlank @Size(max = 150) String name,
            String industry,
            String website,
            String location,
            String description
    ) {}

    public record JobRequest(
            @jakarta.validation.constraints.NotNull Long companyId,
            @NotBlank @Size(max = 160) String title,
            @NotBlank String employmentType,
            String location,
            String description,
            String requirements,
            LocalDate deadline,
            String status
    ) {}

    public record CandidateRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email String email,
            String phone,
            String resumeUrl,
            String education,
            String notes
    ) {}

    public record InterviewRequest(
            @jakarta.validation.constraints.NotNull Long applicationId,
            @jakarta.validation.constraints.NotNull java.time.LocalDateTime scheduledAt,
            @NotBlank String interviewType,
            String meetingLink,
            String notes
    ) {}

    public record InterviewStatusRequest(
            @NotBlank String status,
            String notes
    ) {}

    public record RecruitmentApplicationRequest(
            @jakarta.validation.constraints.NotNull Long jobId,
            @jakarta.validation.constraints.NotNull Long candidateId,
            String coverLetter
    ) {}

    public record StatusRequest(
            @NotBlank String status,
            String hrNotes
    ) {}
}