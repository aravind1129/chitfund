package com.chit.fund.chitFund.domain;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.chit.fund.chitFund.repository.AppUserRepository;
import com.chit.fund.chitFund.util.PhoneNumber;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.admin.phone}")
    private String phone;
    @Value("${app.admin.password}")
    private String password;

    @Override
    public void run(String... args) {
        if (users.existsByRole(Role.ADMIN))
            return; // add: boolean existsByRole(Role role);
        AppUser admin = new AppUser();
        admin.setName("Admin");
        admin.setPhone(PhoneNumber.normalize(phone));
        admin.setPasswordHash(encoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        admin.setRegisteredAt(LocalDateTime.now());
        users.save(admin);
    }
}