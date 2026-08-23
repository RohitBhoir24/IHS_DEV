package com.ryb.ihs.service;

import com.ryb.ihs.dto.OfficeContextResponse;
import com.ryb.ihs.dto.OfficeResponse;
import com.ryb.ihs.model.User;
import com.ryb.ihs.repository.OfficeRepository;
import com.ryb.ihs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OfficeService {

    private final OfficeRepository officeRepository;
    private final UserRepository userRepository;

    public OfficeContextResponse getContext() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findWithOfficeByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        return OfficeContextResponse.builder()
                .userOffice(user.getOffice() == null ? null : OfficeResponse.from(user.getOffice()))
                .offices(officeRepository.findAll().stream().map(OfficeResponse::from).toList())
                .build();
    }
}
