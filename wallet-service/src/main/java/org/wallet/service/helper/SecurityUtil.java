package org.wallet.service.helper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.wallet.service.dto.WalletUserPrincipal;

@Component
public class SecurityUtil {

    public String getCurrentUserEmail() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }

    public Long getCurrentUserId() {
        return getCurrentUser().userId();
    }

    public WalletUserPrincipal getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof WalletUserPrincipal)) {
            throw new IllegalStateException("Authenticated user not found");
        }

        return (WalletUserPrincipal) authentication.getPrincipal();
    }
}
