package com.ryb.ihs.dto;

import lombok.Data;

@Data
public class IndividualRequest {
    private String name;
    private String aadhaar;
    private Integer age;
    private String address;
    private String city;
    private String state;
    private String zip;
}
