package com.nexthire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="interviews")
public class Interview {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="application_id",nullable=false) private RecruitmentApplication application;
    @Column(name="scheduled_at",nullable=false) private LocalDateTime scheduledAt;
    @Column(length=30,nullable=false) private String interviewType;
    @Column(length=30,nullable=false) private String status="SCHEDULED";
    @Column(length=500) private String meetingLink;
    @Column(columnDefinition="TEXT") private String notes;
    @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
    public Long getId(){return id;} public RecruitmentApplication getApplication(){return application;} public void setApplication(RecruitmentApplication v){application=v;}
    public LocalDateTime getScheduledAt(){return scheduledAt;} public void setScheduledAt(LocalDateTime v){scheduledAt=v;}
    public String getInterviewType(){return interviewType;} public void setInterviewType(String v){interviewType=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getMeetingLink(){return meetingLink;} public void setMeetingLink(String v){meetingLink=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
