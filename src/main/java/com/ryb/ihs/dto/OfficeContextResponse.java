package com.ryb.ihs.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OfficeContextResponse {
    private OfficeResponse userOffice;
    private List<OfficeResponse> offices;
}
