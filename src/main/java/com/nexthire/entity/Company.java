package com.nexthire.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "companies")
public class Company {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="created_by", nullable=false) private User createdBy;
    @Column(nullable = false, length = 150) private String name;
    @Column(length = 180) private String industry;
    @Column(length = 180) private String website;
    @Column(length = 180) private String location;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public Long getId(){return id;} public User getCreatedBy(){return createdBy;} public void setCreatedBy(User v){createdBy=v;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getIndustry(){return industry;} public void setIndustry(String v){industry=v;}
    public String getWebsite(){return website;} public void setWebsite(String v){website=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
