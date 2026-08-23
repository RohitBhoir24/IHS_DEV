package com.ryb.ihs.repository;

import com.ryb.ihs.model.Office;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfficeRepository extends JpaRepository<Office, Long> {

    @Override
    @EntityGraph(attributePaths = "region")
    List<Office> findAll();
}
