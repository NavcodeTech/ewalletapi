package org.wallet.service.ai.dto;

public record AddKnowledgeRequest(
        String title,
        String content,
        String source
) {
}
