package org.wallet.service.helper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.wallet.service.entity.PaymentStatus;
import org.wallet.service.entity.Transaction;
import org.wallet.service.entity.TransactionType;
import org.wallet.service.entity.Wallet;
import org.wallet.service.entity.WalletPaymentOrder;
import org.wallet.service.repository.TransactionRepository;
import org.wallet.service.repository.WalletPaymentOrderRepository;
import org.wallet.service.repository.WalletRepository;

@Service
public class PaymentCreditService {

    private final WalletPaymentOrderRepository paymentOrderRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final SecurityUtil securityUtil;

    public PaymentCreditService(
            WalletPaymentOrderRepository paymentOrderRepository,
            WalletRepository walletRepository,
            TransactionRepository transactionRepository, SecurityUtil securityUtil) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.securityUtil = securityUtil;
    }

    @Transactional
    public BigDecimal creditWallet(
            String orderId,
            String paymentId,
            Long authenticatedUserId,
            BigDecimal verifiedAmount) {

        WalletPaymentOrder paymentOrder =
                paymentOrderRepository.findByRazorpayOrderIdForUpdate(orderId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Payment order not found"));

        if (!paymentOrder.getUserId().equals(authenticatedUserId)) {
            throw new IllegalArgumentException("Payment order does not belong to this user");
        }

        // Idempotency: a previously credited order must never be credited again.
        if (paymentOrder.getStatus() == PaymentStatus.PAID) {
            if (!paymentId.equals(paymentOrder.getRazorpayPaymentId())) {
                throw new IllegalStateException(
                        "This order has already been paid with another payment");
            }

            Wallet existingWallet = walletRepository.findByUserId(authenticatedUserId)
                    .orElseThrow(() ->
                            new IllegalStateException("Wallet not found"));

            return existingWallet.getBalance();
        }

        if (paymentOrder.getStatus() != PaymentStatus.CREATED) {
            throw new IllegalStateException("This payment order cannot be processed");
        }

        if (paymentOrder.getRazorpayPaymentId() != null) {
            throw new IllegalStateException("Payment ID is already associated with this order");
        }

        if (paymentOrder.getAmount().compareTo(verifiedAmount) != 0) {
            throw new IllegalArgumentException("Payment amount does not match the order");
        }

        Wallet wallet = walletRepository.findByUserIdForUpdate(authenticatedUserId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Wallet not found. Create the wallet before adding money."));

        BigDecimal newBalance = wallet.getBalance().add(verifiedAmount);
        wallet.setBalance(newBalance);

        paymentOrder.setRazorpayPaymentId(paymentId);
        paymentOrder.setStatus(PaymentStatus.PAID);

        Transaction transaction = new Transaction();
        transaction.setSenderId(null);
        transaction.setReceiverId(authenticatedUserId);
        transaction.setAmount(verifiedAmount);
        transaction.setReferenceId(paymentId);
        transaction.setType(TransactionType.CREDIT);
        transaction.setStatus("SUCCESS");
        transaction.setCreatedAt(LocalDateTime.now().toString());

        walletRepository.save(wallet);
        paymentOrderRepository.save(paymentOrder);
        transactionRepository.save(transaction);

        return newBalance;
    }
}
