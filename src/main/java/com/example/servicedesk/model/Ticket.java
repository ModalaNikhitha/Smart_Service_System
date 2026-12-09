package com.example.servicedesk.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Size(max=140) private String title;
    @NotBlank @Column(length=2000) private String description;
    private String priority;
    private String status;
    private String createdBy;
    private String assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected Ticket() {}
    public Ticket(String title, String description, String priority, String status, String createdBy, String assignedTo) {
        this.title=title; this.description=description; this.priority=priority; this.status=status;
        this.createdBy=createdBy; this.assignedTo=assignedTo;
    }
    @PrePersist void onCreate() { createdAt=LocalDateTime.now(); updatedAt=createdAt; }
    @PreUpdate void onUpdate() { updatedAt=LocalDateTime.now(); }

    public Long getId(){return id;} public String getTitle(){return title;}
    public void setTitle(String title){this.title=title;} public String getDescription(){return description;}
    public void setDescription(String description){this.description=description;}
    public String getPriority(){return priority;} public void setPriority(String priority){this.priority=priority;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public String getCreatedBy(){return createdBy;} public void setCreatedBy(String createdBy){this.createdBy=createdBy;}
    public String getAssignedTo(){return assignedTo;} public void setAssignedTo(String assignedTo){this.assignedTo=assignedTo;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
