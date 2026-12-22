package com.chit.fund.chitFund.repository;

import com.chit.fund.chitFund.domain.Plan;
import com.chit.fund.chitFund.dto.PlanRow;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    // used by createGroup: loads a plan together with its payout schedule in one
    // query
    @EntityGraph(attributePaths = "payouts")
    Optional<Plan> findWithPayoutsById(Long id);

    // used by the N+1 exercise
    @EntityGraph(attributePaths = "payouts")
    @Query("select p from Plan p")
    List<Plan> findAllWithPayouts();

    // used by the admin "all plans" screen
    @Query("""
            select new com.chit.fund.chitFund.dto.PlanRow(
                p.id, p.name, p.potAmount, p.membersCount, p.durationMonths, p.monthlyDue, count(g))
            from Plan p left join ChitGroup g on g.plan = p
            group by p.id, p.name, p.potAmount, p.membersCount, p.durationMonths, p.monthlyDue
            order by p.potAmount
            """)
    List<PlanRow> findPlanRows();
}