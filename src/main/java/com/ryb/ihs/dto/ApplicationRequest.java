package com.ryb.ihs.dto;

import lombok.Data;

import java.util.List;

@Data
public class ApplicationRequest {
    private IndividualRequest applicant;
    private List<String> programs;
    private Long assignedWorkerId;
}
