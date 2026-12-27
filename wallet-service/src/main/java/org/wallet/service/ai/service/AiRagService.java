package org.wallet.service.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class AiRagService {

    private final ChatClient ragChatClient;

    public AiRagService(
            @Qualifier("ragChatClient")
            ChatClient ragChatClient) {

        this.ragChatClient = ragChatClient;
    }

    public String chat(String question) {

        return ragChatClient
                .prompt()
                .user(question)
                .call()
                .content();
    }
}
