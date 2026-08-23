package com.ryb.ihs.repository;

import com.ryb.ihs.model.User;
import com.ryb.ihs.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameAndRole(String username, UserRole role);
    Optional<User> findByUsername(String username);

    @EntityGraph(attributePaths = {"office", "office.region"})
    Optional<User> findWithOfficeByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findByRoleAndIsActiveTrue(UserRole role);
}
