package com.chit.fund.chitFund.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reminder_log")
@Getter
@Setter
@NoArgsConstructor
public class ReminderLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id")
    private Long paymentId;

    private String channel = "SMS";

    @Enumerated(EnumType.STRING)
    private ReminderStatus status;

    private String message;
    private String error;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;
}
