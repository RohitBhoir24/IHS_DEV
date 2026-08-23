package com.ryb.ihs.dto;

import com.ryb.ihs.model.Office;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OfficeResponse {
    private Long id;
    private String name;
    private String region;

    public static OfficeResponse from(Office office) {
        return OfficeResponse.builder()
                .id(office.getId())
                .name(office.getName())
                .region(office.getRegion().getName())
                .build();
    }
}
