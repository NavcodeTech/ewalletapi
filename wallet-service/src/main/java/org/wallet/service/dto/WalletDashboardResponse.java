package org.wallet.service.dto;

import java.math.BigDecimal;

public class WalletDashboardResponse {

    private Long userId;
    private String username;
    private Long walletId;
    private BigDecimal balance;

    public WalletDashboardResponse(
            Long userId,
            String username,
            Long walletId,
            BigDecimal balance
    ) {
        this.userId = userId;
        this.username = username;
        this.walletId = walletId;
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getWalletId() {
        return walletId;
    }

    public void setWalletId(Long walletId) {
        this.walletId = walletId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}