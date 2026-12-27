package org.wallet.service.ai.dto;

public class AiChatResponse {
    String reply;

    public String getReply() {
        return reply;
    }

    public AiChatResponse(String reply) {
        this.reply = reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }
}
