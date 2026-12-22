package com.chit.fund.chitFund.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.domain.Role;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByPhone(String phone);

    boolean existsByRole(Role role);

    boolean existsByPhone(String phone);

    long countByRole(Role role);
}