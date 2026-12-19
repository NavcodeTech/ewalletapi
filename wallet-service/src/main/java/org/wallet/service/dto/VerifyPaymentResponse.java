package org.wallet.service.dto;

import java.math.BigDecimal;

public class VerifyPaymentResponse {

    private String status;
    private String message;
    private String paymentId;
    private BigDecimal walletBalance;

    public VerifyPaymentResponse() {
    }

    public VerifyPaymentResponse(String status, String message,
                                 String paymentId, BigDecimal walletBalance) {
        this.status = status;
        this.message = message;
        this.paymentId = paymentId;
        this.walletBalance = walletBalance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public BigDecimal getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(BigDecimal walletBalance) {
        this.walletBalance = walletBalance;
    }
}
