package org.wallet.service.dto;

public record WalletUserPrincipal(
        Long userId,
        String username
) {
}
