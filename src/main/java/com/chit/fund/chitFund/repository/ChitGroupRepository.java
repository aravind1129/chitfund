package com.chit.fund.chitFund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.chit.fund.chitFund.domain.ChitGroup;
import com.chit.fund.chitFund.domain.GroupStatus;
import com.chit.fund.chitFund.dto.GroupRow;
import com.chit.fund.chitFund.dto.StatusCount;

public interface ChitGroupRepository extends JpaRepository<ChitGroup, Long> {

    @Query("select new com.chit.fund.chitFund.dto.StatusCount(g.status, count(g)) from ChitGroup g group by g.status")
    List<StatusCount> countByStatus();

    @Query("""
            select new com.chit.fund.chitFund.dto.GroupRow(
                g.id, g.name, pl.name, g.status, g.startDate,
                (select count(gm) from GroupMember gm where gm.chitGroup = g),
                (select count(p) from Payment p where p.groupMonth.chitGroup = g
                        and p.status = com.chit.fund.chitFund.domain.PaymentStatus.PAID),
                (select count(p2) from Payment p2 where p2.groupMonth.chitGroup = g))
            from ChitGroup g join g.plan pl
            where g.status in :statuses
            order by g.startDate desc
            """)
    List<GroupRow> findGroupRows(List<GroupStatus> statuses);
}