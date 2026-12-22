package com.chit.fund.chitFund.domain;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class PlanPayoutId implements Serializable {
    @Column(name = "plan_id")
    private Long planId;
    @Column(name = "month_no")
    private int monthNo;
}
