package com.nexthire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="candidates")
public class Candidate {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=100) private String fullName;
    @Column(nullable=false, unique=true, length=160) private String email;
    @Column(length=30) private String phone;
    @Column(length=500) private String resumeUrl;
    @Column(length=180) private String education;
    @Column(columnDefinition="TEXT") private String notes;
    @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
    @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
    public Long getId(){return id;} public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getResumeUrl(){return resumeUrl;} public void setResumeUrl(String v){resumeUrl=v;}
    public String getEducation(){return education;} public void setEducation(String v){education=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
