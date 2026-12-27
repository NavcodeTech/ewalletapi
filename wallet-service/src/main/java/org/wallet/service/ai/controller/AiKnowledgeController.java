package org.wallet.service.ai.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.wallet.service.ai.dto.AddKnowledgeRequest;
import org.wallet.service.ai.dto.KnowledgeSearchRequest;
import org.wallet.service.ai.dto.KnowledgeSearchResponse;
import org.wallet.service.ai.service.AiKnowledgeService;

@RestController
@RequestMapping("/wallet-service/ai/knowledge")
public class AiKnowledgeController {

    private final AiKnowledgeService knowledgeService;

    public AiKnowledgeController(
            AiKnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping("/documents")
    public ResponseEntity<String> addDocument(
            @RequestBody AddKnowledgeRequest request) {

        if (request.title() == null || request.title().isBlank()
                || request.content() == null || request.content().isBlank()
                || request.source() == null || request.source().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Title, content and source are required");
        }

        knowledgeService.addDocument(request);

        return ResponseEntity.ok(
                "Document successfully stored in Qdrant"
        );
    }

    @PostMapping("/search")
    public ResponseEntity<List<KnowledgeSearchResponse>> search(
            @RequestBody KnowledgeSearchRequest request) {

        if (request.query() == null || request.query().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                knowledgeService.search(request.query())
        );
    }
}
