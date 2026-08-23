package com.ryb.ihs.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
public abstract class AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "HISTRY_SEQ_NUM", nullable = false)
    private Long historySequenceNumber = 1L;

    @Column(name = "CREATE_USER_ID", nullable = false)
    private Long createUserId;

    @Column(name = "UPDATE_USER_ID", nullable = false)
    private Long updateUserId;

    @Column(name = "CREATE_DT", nullable = false)
    private LocalDateTime createDate;

    @Column(name = "UPDATE_DT", nullable = false)
    private LocalDateTime updateDate;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createDate = now;
        updateDate = now;
        if (historySequenceNumber == null) {
            historySequenceNumber = 1L;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updateDate = LocalDateTime.now();
        historySequenceNumber = historySequenceNumber + 1;
    }
}
