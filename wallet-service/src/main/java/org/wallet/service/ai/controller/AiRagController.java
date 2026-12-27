package org.wallet.service.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.wallet.service.ai.dto.AiChatRequest;
import org.wallet.service.ai.dto.AiChatResponse;
import org.wallet.service.ai.service.AiRagService;

@RestController
@RequestMapping("/wallet-service/ai/rag")
public class AiRagController {

    private final AiRagService aiRagService;

    public AiRagController(AiRagService aiRagService) {
        this.aiRagService = aiRagService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @RequestBody AiChatRequest request) {

        if (request == null
                || request .getMessage() == null
                || request.getMessage().isBlank()) {

            return ResponseEntity.badRequest().build();
        }

        String reply = aiRagService.chat(request.getMessage());

        return ResponseEntity.ok(
                new AiChatResponse(reply)
        );
    }
}
