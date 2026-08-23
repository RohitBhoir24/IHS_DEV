package com.ryb.ihs.controller;

import com.ryb.ihs.dto.ApiResponse;
import com.ryb.ihs.service.OfficeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/offices")
@RequiredArgsConstructor
public class OfficeController {

    private final OfficeService officeService;

    @GetMapping("/context")
    public ResponseEntity<ApiResponse> getContext() {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Office context fetched successfully")
                .data(officeService.getContext())
                .build());
    }
}