package org.wallet.service.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.wallet.service.ai.dto.AiChatRequest;
import org.wallet.service.ai.dto.AiChatResponse;
import org.wallet.service.ai.service.MockAiAssistantService;

@RestController
@RequestMapping("/wallet-service/ai/assistant")
public class MockAiAssistantController {

    private final MockAiAssistantService assistantService;

    public MockAiAssistantController(
            MockAiAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @RequestBody AiChatRequest request) {

        if (request == null
                || request.getMessage() == null
                || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        String reply = assistantService.chat(request.getMessage());

        return ResponseEntity.ok(new AiChatResponse(reply));
    }
}
