package com.ryb.ihs.dto;

import com.ryb.ihs.model.Application;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Data
@Builder
public class ApplicationResponse {
    private Long id;
    private String applicationNumber;
    private IndividualResponse applicant;
    private List<String> programs;
    private Long assignedWorkerId;
    private String status;
    private LocalDateTime createdAt;

    public static ApplicationResponse from(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
            .applicationNumber(application.getApplicationNumber())
                .applicant(IndividualResponse.from(application.getIndividual()))
                .programs(Arrays.asList(application.getPrograms().split(",")))
                .assignedWorkerId(application.getAssignedWorkerId())
                .status(application.getStatus().name())
                .createdAt(application.getCreateDate())
                .build();
    }
}
