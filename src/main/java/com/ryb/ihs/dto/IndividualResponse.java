package com.ryb.ihs.dto;

import com.ryb.ihs.model.Individual;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class IndividualResponse {
    private Long id;
    private String name;
    private String aadhaar;
    private Integer age;
    private String address;
    private String city;
    private String state;
    private String zip;
    private List<ApplicationSummaryResponse> applications;

    public static IndividualResponse from(Individual individual) {
        return IndividualResponse.builder()
                .id(individual.getId())
                .name(individual.getName())
                .aadhaar(individual.getAadhaar())
                .age(individual.getAge())
                .address(individual.getAddress())
                .city(individual.getCity())
                .state(individual.getState())
                .zip(individual.getZip())
                .applications(individual.getApplications().stream()
                    .map(ApplicationSummaryResponse::from)
                    .toList())
                .build();
    }
}
