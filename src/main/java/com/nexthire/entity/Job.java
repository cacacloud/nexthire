package com.nexthire.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="company_id", nullable=false) private Company company;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="created_by", nullable=false) private User createdBy;
    @Column(nullable=false, length=160) private String title;
    @Column(nullable=false, length=40) private String employmentType;
    @Column(length=120) private String location;
    @Column(length=30, nullable=false) private String status = "DRAFT";
    @Column(columnDefinition="TEXT") private String description;
    @Column(columnDefinition="TEXT") private String requirements;
    private LocalDate deadline;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){LocalDateTime n=LocalDateTime.now(); if(createdAt==null)createdAt=n; updatedAt=n;}
    @PreUpdate void onUpdate(){updatedAt=LocalDateTime.now();}
    public Long getId(){return id;} public Company getCompany(){return company;} public void setCompany(Company v){company=v;}
    public User getCreatedBy(){return createdBy;} public void setCreatedBy(User v){createdBy=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getEmploymentType(){return employmentType;} public void setEmploymentType(String v){employmentType=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getRequirements(){return requirements;} public void setRequirements(String v){requirements=v;}
    public LocalDate getDeadline(){return deadline;} public void setDeadline(LocalDate v){deadline=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
