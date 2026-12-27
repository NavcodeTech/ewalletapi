package org.wallet.service.ai.service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.wallet.service.ai.tools.WalletTools;
import org.wallet.service.ai.tools.WalletTools.TransactionInfo;

@Service
public class MockAiAssistantService {

    private final WalletTools walletTools;

    public MockAiAssistantService(WalletTools walletTools) {
        this.walletTools = walletTools;
    }

    public String chat(String message) {

        String query = message.toLowerCase().trim();

        try {
            if (query.contains("balance")) {
                return getBalance();
            }

            if (query.contains("recent transaction")
                    || query.contains("transaction history")
                    || query.contains("show transactions")
                    || query.contains("my transactions")) {
                return getRecentTransactions();
            }

            if (query.contains("transaction")) {
                Matcher matcher = Pattern.compile("\\b\\d+\\b")
                        .matcher(query);

                if (matcher.find()) {
                    return getTransactionDetails(
                            Long.parseLong(matcher.group())
                    );
                }

                return "Please provide a transaction ID to retrieve its details.";
            }

            if (query.contains("transfer") || query.contains("policy")) {
                return getTransferPolicy();
            }

            return """
                    Hello! I am your NavTech Wallet Assistant.

                    You can ask me about:
                    1. Your current wallet balance
                    2. Your recent transactions
                    3. A specific transaction using its ID
                    4. Wallet transfer policy
                    """;

        } catch (Exception exception) {
            return "I couldn't retrieve that information. Please try again.";
        }
    }

    private String getBalance() {

        WalletTools.WalletBalance result =
                walletTools.getWalletBalance();

        return "Your current wallet balance is "
                + result.balance() + ".";
    }

    private String getRecentTransactions() {

        List<TransactionInfo> transactions =
                walletTools.getRecentTransactions();

        if (transactions.isEmpty()) {
            return "You don't have any transactions yet.";
        }

        StringBuilder response =
                new StringBuilder("Here are your five most recent transactions:\n\n");

        for (TransactionInfo txn : transactions) {

            response.append("Transaction ID: ")
                    .append(txn.transactionId())
                    .append("\nType: ")
                    .append(txn.type())
                    .append("\nAmount: ")
                    .append(txn.amount())
                    .append("\nStatus: ")
                    .append(txn.status())
                    .append("\nDate: ")
                    .append(txn.createdAt())
                    .append("\n\n");
        }

        return response.toString();
    }

    private String getTransactionDetails(Long transactionId) {

        TransactionInfo txn =
                walletTools.getTransactionDetails(transactionId);

        return """
                Transaction Details:

                Transaction ID: %s
                Amount: %s
                Type: %s
                Status: %s
                Reference ID: %s
                Created At: %s
                """.formatted(
                txn.transactionId(),
                txn.amount(),
                txn.type(),
                txn.status(),
                txn.referenceId(),
                txn.createdAt()
        );
    }

    private String getTransferPolicy() {

        return """
                NavTech Wallet Transfer Policy:

                1. Both sender and receiver must be registered users.
                2. The sender must have sufficient wallet balance.
                3. The sender's wallet is debited and the receiver's wallet is credited.
                4. Every transfer must have a unique reference ID to prevent duplicate processing.

                This assistant is currently running in development mode.
                """;
    }
}
