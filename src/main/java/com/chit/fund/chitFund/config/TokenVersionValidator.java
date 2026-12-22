package com.chit.fund.chitFund.config;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.chit.fund.chitFund.domain.AppUser;
import com.chit.fund.chitFund.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TokenVersionValidator implements OAuth2TokenValidator<Jwt> {

    private final AppUserRepository users;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        try {
            Long userId = Long.valueOf(jwt.getSubject());
            Number ver = jwt.getClaim("ver");
            AppUser user = users.findById(userId).orElse(null);
            if (user != null && user.isActive() && ver != null
                    && user.getTokenVersion() == ver.intValue()) {
                return OAuth2TokenValidatorResult.success();
            }
        } catch (RuntimeException ignored) {
        }
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "Token is no longer valid", null));
    }
}