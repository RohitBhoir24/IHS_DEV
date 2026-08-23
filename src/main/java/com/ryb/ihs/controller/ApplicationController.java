package com.ryb.ihs.controller;

import com.ryb.ihs.dto.ApiResponse;
import com.ryb.ihs.dto.ApplicationRequest;
import com.ryb.ihs.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/applications")
    public ResponseEntity<ApiResponse> create(@RequestBody ApplicationRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.builder()
                    .success(true)
                    .message("Application created successfully")
                    .data(applicationService.create(request))
                    .build());
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(ApiResponse.builder()
                    .success(false).message(exception.getMessage()).build());
        }
    }

    @GetMapping("/individuals/search")
    public ResponseEntity<ApiResponse> search(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Individuals found")
                .data(java.util.Map.of("individuals", applicationService.searchIndividuals(query)))
                .build());
    }

    @GetMapping("/workers")
    public ResponseEntity<ApiResponse> workers() {
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Workers fetched successfully")
                .data(applicationService.findWorkers())
                .build());
    }
}
