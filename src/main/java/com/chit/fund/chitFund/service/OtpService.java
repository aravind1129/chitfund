package com.chit.fund.chitFund.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.domain.OtpCode;
import com.chit.fund.chitFund.dto.OtpPurpose;
import com.chit.fund.chitFund.repository.OtpCodeRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration TTL = Duration.ofMinutes(10);
    private static final Duration COOLDOWN = Duration.ofMinutes(1);

    private final OtpCodeRepository repo;
    private final PasswordEncoder encoder;
    private final NotificationService notifier;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public void issue(AppUser user, OtpPurpose purpose, String targetPhone) {
        LocalDateTime now = LocalDateTime.now();
        Optional<OtpCode> last = repo.findTopByUserIdAndPurposeOrderByCreatedAtDesc(user.getId(), purpose);
        if (last.isPresent() && last.get().getCreatedAt().isAfter(now.minus(COOLDOWN))) {
            return; // silently skip: no error, so nothing leaks about this phone
        }
        repo.invalidateOpen(user.getId(), purpose);

        String code = String.format("%06d", random.nextInt(1_000_000));
        OtpCode otp = new OtpCode();
        otp.setUser(user);
        otp.setPurpose(purpose);
        otp.setTargetPhone(targetPhone);
        otp.setCodeHash(encoder.encode(code));
        otp.setExpiresAt(now.plus(TTL));
        otp.setCreatedAt(now);
        repo.save(otp);

        notifier.sendOtp(targetPhone != null ? targetPhone : user.getPhone(), code);
    }

    @Transactional
    public Optional<OtpCode> verifyAndConsume(AppUser user, OtpPurpose purpose, String code) {
        Optional<OtpCode> found = repo.findTopByUserIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(user.getId(), purpose);
        if (found.isEmpty())
            return Optional.empty();

        OtpCode otp = found.get();
        if (otp.getExpiresAt().isBefore(LocalDateTime.now()) || otp.getAttempts() >= MAX_ATTEMPTS) {
            return Optional.empty();
        }
        if (!encoder.matches(code, otp.getCodeHash())) {
            otp.setAttempts(otp.getAttempts() + 1);
            return Optional.empty();
        }
        otp.setUsed(true);
        return Optional.of(otp);
    }

    public boolean verify(AppUser user, OtpPurpose purpose, String code) {
        return verifyAndConsume(user, purpose, code).isPresent();
    }
}
