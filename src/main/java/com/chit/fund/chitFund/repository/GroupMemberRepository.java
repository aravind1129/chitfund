package com.chit.fund.chitFund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.chit.fund.chitFund.domain.GroupMember;
import com.chit.fund.chitFund.dto.GroupSummary;
import com.chit.fund.chitFund.dto.MemberView;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    @Query("""
            select new com.chit.fund.chitFund.dto.GroupSummary(
                g.id, g.name, p.name, g.startDate)
            from GroupMember gm
            join gm.chitGroup g
            join g.plan p
            where gm.user.id = :userId
            order by g.startDate desc
            """)
    List<GroupSummary> findGroupSummariesForUser(Long userId);

    boolean existsByChitGroupIdAndUserId(Long groupId, Long userId);

    @Query("""
            select new com.chit.fund.chitFund.dto.MemberView(gm.slotNo, u.name)
            from GroupMember gm join gm.user u
            where gm.chitGroup.id = :groupId
            order by gm.slotNo
            """)
    List<MemberView> findMemberViews(Long groupId);
}