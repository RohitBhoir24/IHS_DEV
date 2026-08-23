package com.ryb.ihs.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkerResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
}
