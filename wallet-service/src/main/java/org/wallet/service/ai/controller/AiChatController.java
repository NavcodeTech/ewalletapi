package org.wallet.service.ai.controller;

import org.wallet.service.ai.dto.AiChatRequest;
import org.wallet.service.ai.dto.AiChatResponse;
import org.wallet.service.ai.service.AiChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallet-service/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @RequestBody AiChatRequest request) {

        if (request == null || request.getMessage() == null
                || request.getMessage().isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .build();
        }

        String reply = aiChatService.chat(request.getMessage());

        return ResponseEntity.ok(
                new AiChatResponse(reply)
        );
    }
}
