package com.ryb.ihs.service;

import com.ryb.ihs.dto.ApplicationRequest;
import com.ryb.ihs.dto.ApplicationResponse;
import com.ryb.ihs.dto.IndividualResponse;
import com.ryb.ihs.dto.WorkerResponse;
import com.ryb.ihs.model.Application;
import com.ryb.ihs.model.Individual;
import com.ryb.ihs.model.User;
import com.ryb.ihs.model.UserRole;
import com.ryb.ihs.repository.ApplicationRepository;
import com.ryb.ihs.repository.IndividualRepository;
import com.ryb.ihs.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private static final Set<String> VALID_PROGRAMS = Set.of("SNAP", "TANF", "MEDICAID");

    private final ApplicationRepository applicationRepository;
    private final IndividualRepository individualRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    void createApplicationNumberSequence() {
        jdbcTemplate.execute("CREATE SEQUENCE IF NOT EXISTS application_number_seq START WITH 1 INCREMENT BY 1");
        jdbcTemplate.execute("UPDATE ar_application SET app_num = 'A' || LPAD(id::text, 4, '0') WHERE app_num IS NULL");
        Long highestNumber = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(app_num, 2) AS BIGINT)), 0) FROM ar_application",
                Long.class);
        jdbcTemplate.execute("SELECT setval('application_number_seq', " + Math.max(highestNumber, 1L) + ")");
        jdbcTemplate.execute("ALTER TABLE ar_application ALTER COLUMN app_num SET NOT NULL");
    }

    public ApplicationResponse create(ApplicationRequest request) {
        User currentUser = currentUser();
        Individual individual = findOrCreateIndividual(request);
        User worker = userRepository.findById(request.getAssignedWorkerId())
                .orElseThrow(() -> new IllegalArgumentException("Assigned worker not found"));
        if (worker.getRole() != UserRole.WORKER || !worker.getIsActive()) {
            throw new IllegalArgumentException("Assigned user is not an active worker");
        }

        Application application = new Application();
        application.setApplicationNumber(nextApplicationNumber());
        application.setIndividual(individual);
        application.setPrograms(normalizePrograms(request.getPrograms()));
        application.setAssignedWorkerId(worker.getId());
        application.setCreateUserId(currentUser.getId());
        application.setUpdateUserId(currentUser.getId());
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    private String nextApplicationNumber() {
        return String.format("A%04d", applicationRepository.nextApplicationNumber());
    }

    public List<IndividualResponse> searchIndividuals(String query) {
        if (query == null || query.isBlank()) {
            return individualRepository.findAll().stream().map(IndividualResponse::from).toList();
        }
        return individualRepository
                .findByAadhaarContainingIgnoreCaseOrNameContainingIgnoreCase(query, query)
                .stream().map(IndividualResponse::from).toList();
    }

    public List<WorkerResponse> findWorkers() {
        return userRepository.findByRoleAndIsActiveTrue(UserRole.WORKER).stream()
                .map(worker -> WorkerResponse.builder()
                        .id(worker.getId())
                        .name(worker.getUsername())
                        .email(worker.getEmail())
                        .role("Application Worker")
                        .build())
                .toList();
    }

    private Individual findOrCreateIndividual(ApplicationRequest request) {
        if (request == null || request.getApplicant() == null) {
            throw new IllegalArgumentException("Applicant is required");
        }
        var applicant = request.getApplicant();
        require(applicant.getName(), "Name");
        require(applicant.getAadhaar(), "Aadhaar");
        require(applicant.getAddress(), "Address");
        require(applicant.getCity(), "City");
        require(applicant.getState(), "State");
        require(applicant.getZip(), "ZIP");
        if (applicant.getAge() == null || applicant.getAge() < 0) {
            throw new IllegalArgumentException("Age is required");
        }
        if (!applicant.getAadhaar().matches("\\d{12}")) {
            throw new IllegalArgumentException("Aadhaar must contain 12 digits");
        }

        Individual individual = individualRepository.findByAadhaar(applicant.getAadhaar()).orElseGet(Individual::new);
        individual.setName(applicant.getName());
        individual.setAadhaar(applicant.getAadhaar());
        individual.setAge(applicant.getAge());
        individual.setAddress(applicant.getAddress());
        individual.setCity(applicant.getCity());
        individual.setState(applicant.getState());
        individual.setZip(applicant.getZip());
        Long userId = currentUser().getId();
        if (individual.getCreateUserId() == null) {
            individual.setCreateUserId(userId);
        }
        individual.setUpdateUserId(userId);
        return individualRepository.save(individual);
    }

    private String normalizePrograms(List<String> programs) {
        if (programs == null || programs.isEmpty()) {
            throw new IllegalArgumentException("At least one program is required");
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String program : programs) {
            String value = program == null ? "" : program.trim().toUpperCase(Locale.ROOT);
            if (!VALID_PROGRAMS.contains(value)) {
                throw new IllegalArgumentException("Invalid program. Must be SNAP, TANF, or MEDICAID");
            }
            normalized.add(value);
        }
        return String.join(",", normalized);
    }

    private User currentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("Authenticated user is required");
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    private void require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
