package org.wallet.service.ai.dto;

import java.util.Map;

public record KnowledgeSearchResponse(
        String content,
        Map<String, Object> metadata
) {
}
