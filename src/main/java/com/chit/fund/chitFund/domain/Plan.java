package com.chit.fund.chitFund.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "plan")
@Getter
@Setter
@NoArgsConstructor
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(name = "pot_amount")
    private BigDecimal potAmount;
    @Column(name = "members_count")
    private int membersCount;
    @Column(name = "duration_months")
    private int durationMonths;
    @Column(name = "monthly_due")
    private BigDecimal monthlyDue;

    @OneToMany(mappedBy = "plan")
    private List<PlanPayout> payouts = new ArrayList<>();
}
