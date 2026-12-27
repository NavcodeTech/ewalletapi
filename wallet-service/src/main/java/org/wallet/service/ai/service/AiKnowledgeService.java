package org.wallet.service.ai.service;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import org.wallet.service.ai.dto.AddKnowledgeRequest;
import org.wallet.service.ai.dto.KnowledgeSearchResponse;

@Service
public class AiKnowledgeService {

    private final VectorStore vectorStore;

    private final TokenTextSplitter textSplitter =
            TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .withMinChunkSizeChars(100)
                    .withMinChunkLengthToEmbed(10)
                    .withMaxNumChunks(1000)
                    .withKeepSeparator(true)
                    .build();

    public AiKnowledgeService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void addDocument(AddKnowledgeRequest request) {

        FilterExpressionBuilder filterBuilder =
                new FilterExpressionBuilder();

        // Remove previous chunks for this document
        vectorStore.delete(
                filterBuilder
                        .eq("source", request.source())
                        .build()
        );

        Map<String, Object> metadata = Map.of(
                "title", request.title(),
                "source", request.source(),
                "category", "NAVTECH_KNOWLEDGE"
        );

        Document document = new Document(
                request.content(),
                metadata
        );

        // Split document into smaller chunks
        List<Document> chunks =
                textSplitter.apply(List.of(document));

        // Store chunks in Qdrant
        vectorStore.add(chunks);

        System.out.println(
                "Source: " + request.source()
                        + " | Chunks created: " + chunks.size()
        );
    }

    public List<KnowledgeSearchResponse> search(String query) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );

        return documents.stream()
                .map(document -> new KnowledgeSearchResponse(
                        document.getText(),
                        document.getMetadata()
                ))
                .toList();
    }
}
