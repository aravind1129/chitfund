package com.chit.fund.chitFund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chit.fund.chitFund.domain.GroupMonth;

public interface GroupMonthRepository extends JpaRepository<GroupMonth, Long> {
    Optional<GroupMonth> findByChitGroupIdAndMonthNo(Long groupId, int monthNo);

    List<GroupMonth> findByChitGroupIdOrderByMonthNo(Long groupId); // used later by the admin matrix

}
