package com.nexthire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="recruitment_applications", uniqueConstraints=@UniqueConstraint(columnNames={"job_id","candidate_id"}))
public class RecruitmentApplication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="job_id", nullable=false) private Job job;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="candidate_id", nullable=false) private Candidate candidate;
    @Column(nullable=false, length=30) private String status="APPLIED";
    @Column(columnDefinition="TEXT") private String coverLetter;
    @Column(columnDefinition="TEXT") private String hrNotes;
    @Column(name="applied_at", nullable=false, updatable=false) private LocalDateTime appliedAt;
    @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){LocalDateTime n=LocalDateTime.now(); if(appliedAt==null)appliedAt=n; updatedAt=n;}
    @PreUpdate void onUpdate(){updatedAt=LocalDateTime.now();}
    public Long getId(){return id;} public Job getJob(){return job;} public void setJob(Job v){job=v;}
    public Candidate getCandidate(){return candidate;} public void setCandidate(Candidate v){candidate=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getCoverLetter(){return coverLetter;} public void setCoverLetter(String v){coverLetter=v;}
    public String getHrNotes(){return hrNotes;} public void setHrNotes(String v){hrNotes=v;}
    public LocalDateTime getAppliedAt(){return appliedAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
