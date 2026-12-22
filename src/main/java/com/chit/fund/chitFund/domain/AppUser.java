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
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phone;
    @Column(name = "password_hash")
    private String passwordHash; // null until the member registers
    @Column(name = "registered_at")
    private LocalDateTime registeredAt; // null until the member registers
    @Enumerated(EnumType.STRING)
    private Role role;
    private boolean active;
    @Column(name = "token_version")
    private int tokenVersion;
}