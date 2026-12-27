package org.wallet.service.ai.config;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.wallet.service.ai.tools.WalletTools;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {

        return builder
                .defaultSystem("""
                    You are NavTech Wallet AI Assistant.

                    You help users understand:
                    - Digital wallets
                    - Payments and transfers
                    - Banking concepts
                    - Financial technology
                    - General wallet application features

                    Be friendly, clear and concise.
                    
                    Keep answers concise and practical.
                    Use a maximum of 5 bullet points.
                    Avoid unnecessary introductions.

                    Do not claim to have accessed a user's
                    wallet balance, transaction history or
                    personal financial information.

                    You do not have access to live wallet
                    data in this version.
                    """)
                .build();
    }

    @Bean("ragChatClient")
    public ChatClient ragChatClient(
            ChatClient.Builder builder,
            VectorStore vectorStore,
            WalletTools walletTools) {

        QuestionAnswerAdvisor ragAdvisor =
                QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(
                                SearchRequest.builder()
                                        .topK(3)
                                        .similarityThreshold(0.60)
                                        .build()
                        )
                        .build();

        return builder
                .defaultSystem("""
    You are NavTech Wallet Assistant.

    You have access to two information sources:

    1. NavTech Knowledge Base through the RAG advisor.
    2. Live wallet information through wallet tools.

    RULES FOR LIVE WALLET DATA:

    - If the user asks about their current wallet balance,
      call getWalletBalance.
    - If the user asks about recent transactions,
      call getRecentTransactions.
    - If the user asks about a specific transaction,
      call getTransactionDetails.
    - Always use the tool result for live financial information.
    - Never invent wallet balances or transaction details.
    - Never ask the user for their user ID.
    - Do not use policy documents as a substitute for live wallet data.

    RULES FOR KNOWLEDGE BASE QUESTIONS:

    - Use retrieved documents for wallet policies and procedures.
    - If the knowledge base does not contain the answer, say:
      "I don't have enough information in the NavTech knowledge base to answer this."

    Never confuse policy information with live financial information.
    """)
                .defaultAdvisors(ragAdvisor)
                .defaultTools(walletTools)
                .build();
    }
}