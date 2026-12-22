package com.chit.fund.chitFund.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.chit.fund.chitFund.domain.OtpCode;
import com.chit.fund.chitFund.dto.OtpPurpose;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
    Optional<OtpCode> findTopByUserIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(Long userId, OtpPurpose purpose);

    Optional<OtpCode> findTopByUserIdAndPurposeOrderByCreatedAtDesc(Long userId, OtpPurpose purpose);

    @Modifying
    @Query("update OtpCode o set o.used = true where o.user.id = :userId and o.purpose = :purpose and o.used = false")
    void invalidateOpen(Long userId, OtpPurpose purpose);
}