package com.ryb.ihs.repository;

import com.ryb.ihs.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

	@Query(value = "SELECT nextval('application_number_seq')", nativeQuery = true)
	Long nextApplicationNumber();
}
