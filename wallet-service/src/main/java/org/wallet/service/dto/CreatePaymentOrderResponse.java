package org.wallet.service.dto;

public class CreatePaymentOrderResponse {
    private String keyId;
    private String orderId;
    private Long amount; // Razorpay expects paise
    private String currency;
    private String name;
    private String description;

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CreatePaymentOrderResponse(
            String keyId,
            String orderId,
            Long amount,
            String currency,
            String name,
            String description) {
        this.keyId = keyId;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.name = name;
        this.description = description;
    }

    public String getKeyId() { return keyId; }
    public String getOrderId() { return orderId; }
    public Long getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
