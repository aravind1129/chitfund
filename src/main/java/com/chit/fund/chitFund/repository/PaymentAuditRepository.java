package com.chit.fund.chitFund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chit.fund.chitFund.domain.PaymentAudit;

public interface PaymentAuditRepository extends JpaRepository<PaymentAudit, Long> {
}