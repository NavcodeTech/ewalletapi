package org.wallet.service.ai.dto;

public class AiChatRequest {
    String message;

    public String getMessage() {
        return message;
    }

    public AiChatRequest(String message) {
        this.message = message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
