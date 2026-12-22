package com.chit.fund.chitFund.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "chit_group")
@Getter
@Setter
@NoArgsConstructor
public class ChitGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    private String name;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "due_day")
    private int dueDay;

    @Enumerated(EnumType.STRING)
    @Column(name = "selection_mode")
    private SelectionMode selectionMode = SelectionMode.ADMIN;

    @Enumerated(EnumType.STRING)
    private GroupStatus status = GroupStatus.ACTIVE;
}
