package com.ryb.ihs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "AR_APPLICATION")
@Getter
@Setter
@NoArgsConstructor
public class Application extends AuditableEntity {

    @Column(name = "APP_NUM", unique = true, length = 20)
    private String applicationNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "INDIVIDUAL_ID", nullable = false)
    private Individual individual;

    @Column(name = "PROGRAMS", nullable = false, length = 255)
    private String programs;

    @Column(name = "ASSIGNED_WORKER_ID", nullable = false)
    private Long assignedWorkerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 50)
    private ApplicationStatus status = ApplicationStatus.ASSIGNED;

    @Column(name = "SUBMISSION_DT", nullable = false)
    private LocalDateTime submissionDate;

    @Override
    protected void onCreate() {
        super.onCreate();
        if (submissionDate == null) {
            submissionDate = LocalDateTime.now();
        }
    }
}
