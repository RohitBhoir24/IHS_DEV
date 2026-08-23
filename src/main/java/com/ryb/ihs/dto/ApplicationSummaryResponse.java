package com.ryb.ihs.dto;

import com.ryb.ihs.model.Application;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApplicationSummaryResponse {
    private Long id;
    private String applicationNumber;
    private String programs;
    private Long assignedWorkerId;
    private String status;
    private LocalDateTime createdAt;

    public static ApplicationSummaryResponse from(Application application) {
        return ApplicationSummaryResponse.builder()
                .id(application.getId())
                .applicationNumber(application.getApplicationNumber())
                .programs(application.getPrograms())
                .assignedWorkerId(application.getAssignedWorkerId())
                .status(application.getStatus().name())
                .createdAt(application.getCreateDate())
                .build();
    }
}