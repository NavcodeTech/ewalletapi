package org.wallet.service.ai.tools;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.wallet.service.dto.TransactionHistoryResponse;
import org.wallet.service.entity.Transaction;
import org.wallet.service.helper.WalletHelper;

@Component
public class WalletTools {

    private final WalletHelper walletHelper;

    public WalletTools(WalletHelper walletHelper) {
        this.walletHelper = walletHelper;
    }

    @Tool(description = """
            Retrieves the current authenticated user's wallet balance.
            Use this tool when the user asks about their current balance.
            Do not accept or request a user ID.
            """)
    public WalletBalance getWalletBalance() {

        BigDecimal balance = walletHelper.getBalance();
        System.out.println(">>> AI TOOL CALLED: getWalletBalance"+ balance);

        return new WalletBalance(balance);
    }

    @Tool(description = """
            Retrieves the five most recent transactions belonging to the
            currently authenticated user. Includes transactions where the
            user is either sender or receiver. Use this for recent transaction
            history questions. Do not accept or request a user ID.
            """)
    public List<TransactionInfo> getRecentTransactions() {

        return walletHelper.getAllTransaction()
                .stream()
                .sorted(Comparator.comparing(
                        TransactionHistoryResponse::createdAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(5)
                .map(this::toTransactionInfo)
                .toList();
    }

    @Tool(description = """
            Retrieves details of a transaction by its transaction ID.
            The transaction must belong to the currently authenticated user,
            either as sender or receiver.
            """)
    public TransactionInfo getTransactionDetails(
            @ToolParam(description = "The transaction ID to look up")
            Long transactionId) {

        Transaction txn =
                walletHelper.getCurrentUserTransactionById(transactionId);

        return toTransactionInfo(txn);
    }

    private TransactionInfo toTransactionInfo(Transaction txn) {

        return new TransactionInfo(
                txn.getId(),
                txn.getSenderId(),
                txn.getReceiverId(),
                txn.getAmount(),
                txn.getType().name(),
                txn.getStatus(),
                txn.getCreatedAt(),
                txn.getReferenceId()
        );
    }

    private TransactionInfo toTransactionInfo(TransactionHistoryResponse txn) {

        return new TransactionInfo(
                txn.id(),
                txn.senderId(),
                txn.receiverId(),
                txn.amount(),
                txn.type().name(),
                txn.status(),
                txn.createdAt(),
                txn.referenceId()
        );
    }

    public record WalletBalance(BigDecimal balance) {}

    public record TransactionInfo(
            Long transactionId,
            Long senderId,
            Long receiverId,
            BigDecimal amount,
            String type,
            String status,
            String createdAt,
            String referenceId
    ) {}
}
