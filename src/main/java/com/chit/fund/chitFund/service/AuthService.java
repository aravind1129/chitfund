package com.chit.fund.chitFund.service;

import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.domain.OtpCode;
import com.chit.fund.chitFund.dto.OtpPurpose;
import com.chit.fund.chitFund.expection.InvalidCredentialsException;
import com.chit.fund.chitFund.expection.InvalidOtpException;
import com.chit.fund.chitFund.repository.AppUserRepository;
import com.chit.fund.chitFund.util.PhoneNumber;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository userRepository;
    private final OtpService otpService;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;

    private static final String DUMMY_HASH = new BCryptPasswordEncoder().encode("not-a-real-password");

    @Transactional
    public void requestRegistrationOtp(String rawPhone) {
        String phone = PhoneNumber.normalize(rawPhone);
        userRepository.findByPhone(phone)
                .filter(u -> u.isActive() && u.getRegisteredAt() == null)
                .ifPresent(u -> otpService.issue(u, OtpPurpose.REGISTER, null));
        // same (empty) outcome whether or not the phone exists
    }

    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void completeRegistration(String rawPhone, String code, String password) {
        validatePassword(password); // before the OTP, so a weak password doesn't burn it
        AppUser user = userRepository.findByPhone(PhoneNumber.normalize(rawPhone))
                .filter(u -> u.isActive() && u.getRegisteredAt() == null)
                .orElseThrow(InvalidOtpException::new);
        if (!otpService.verify(user, OtpPurpose.REGISTER, code)) {
            throw new InvalidOtpException(); // attempts counter still commits
        }
        user.setPasswordHash(encoder.encode(password));
        user.setRegisteredAt(LocalDateTime.now());
    }

    public String login(String rawPhone, String password) {
        AppUser user = null;
        try {
            user = userRepository.findByPhone(PhoneNumber.normalize(rawPhone)).orElse(null);
        } catch (IllegalArgumentException ignored) {
        }

        // always do one BCrypt comparison, so "no such user" takes about as long as
        // "wrong password"
        String hash = (user != null && user.getPasswordHash() != null) ? user.getPasswordHash() : DUMMY_HASH;
        boolean passwordOk = encoder.matches(password, hash);

        if (user == null || !passwordOk || !user.isActive() || user.getRegisteredAt() == null) {
            throw new InvalidCredentialsException(); // one message for every failure
        }
        return tokenService.issue(user);
    }

    @Transactional
    public void requestPasswordReset(String rawPhone) {
        userRepository.findByPhone(PhoneNumber.normalize(rawPhone))
                .filter(u -> u.isActive() && u.getRegisteredAt() != null)
                .ifPresent(u -> otpService.issue(u, OtpPurpose.RESET_PASSWORD, null));
    }

    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void resetPassword(String rawPhone, String code, String newPassword) {
        validatePassword(newPassword);
        AppUser user = userRepository.findByPhone(PhoneNumber.normalize(rawPhone))
                .filter(u -> u.isActive() && u.getRegisteredAt() != null)
                .orElseThrow(InvalidOtpException::new);
        if (!otpService.verify(user, OtpPurpose.RESET_PASSWORD, code)) {
            throw new InvalidOtpException();
        }
        user.setPasswordHash(encoder.encode(newPassword));
        user.setTokenVersion(user.getTokenVersion() + 1); // every old token dies now
    }

    @Transactional
    public void requestPhoneChange(Long userId, String currentPassword, String rawNewPhone) {
        AppUser user = userRepository.findById(userId).orElseThrow(InvalidCredentialsException::new);
        if (!encoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        String newPhone = PhoneNumber.normalize(rawNewPhone);
        if (newPhone.equals(user.getPhone()) || userRepository.existsByPhone(newPhone)) {
            return; // same response as success, so we don't reveal which numbers are in use
        }
        otpService.issue(user, OtpPurpose.CHANGE_PHONE, newPhone); // the code goes to the NEW number
    }

    @Transactional(noRollbackFor = InvalidOtpException.class)
    public void confirmPhoneChange(Long userId, String code) {
        AppUser user = userRepository.findById(userId).orElseThrow(InvalidOtpException::new);
        OtpCode otp = otpService.verifyAndConsume(user, OtpPurpose.CHANGE_PHONE, code)
                .orElseThrow(InvalidOtpException::new);
        try {
            user.setPhone(otp.getTargetPhone());
            userRepository.saveAndFlush(user); // forces the UNIQUE check right now
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("That number can't be used");
        }
        user.setTokenVersion(user.getTokenVersion() + 1);
        log.info("AUDIT phone changed for user {}", userId);
    }

    private void validatePassword(String p) {
        if (p == null || p.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
