package org.wallet.service.helper;

import com.razorpay.*;
import jakarta.validation.Valid;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.wallet.service.dto.CreatePaymentOrderRequest;
import org.wallet.service.dto.CreatePaymentOrderResponse;
import org.wallet.service.dto.VerifyPaymentRequest;
import org.wallet.service.dto.VerifyPaymentResponse;
import org.wallet.service.entity.PaymentStatus;
import org.wallet.service.entity.WalletPaymentOrder;
import org.wallet.service.repository.WalletPaymentOrderRepository;
import org.wallet.service.repository.WalletRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class PaymentService {
    private final WalletPaymentOrderRepository paymentRepository;
    private final SecurityUtil securityUtil;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;


    private final WalletPaymentOrderRepository paymentOrderRepository;
    private final PaymentCreditService paymentCreditService;
    private final WalletRepository walletRepository;

    public PaymentService(
            WalletPaymentOrderRepository paymentRepository,
            SecurityUtil securityUtil, WalletPaymentOrderRepository paymentOrderRepository, PaymentCreditService paymentCreditService, WalletRepository walletRepository) {
        this.paymentRepository = paymentRepository;
        this.securityUtil = securityUtil;
        this.paymentOrderRepository = paymentOrderRepository;
        this.paymentCreditService = paymentCreditService;
        this.walletRepository = walletRepository;
    }

    public CreatePaymentOrderResponse createOrder(
            @Valid CreatePaymentOrderRequest request) {

        BigDecimal amount = request.getAmount();

        if (amount == null ||
                amount.compareTo(new BigDecimal("1.00")) < 0 ||
                amount.compareTo(new BigDecimal("50000.00")) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount must be between ₹1 and ₹50,000"
            );
        }

        if (keyId == null || keyId.isBlank() ||
                keySecret == null || keySecret.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Razorpay test credentials are not configured"
            );
        }

        Long userId = securityUtil.getCurrentUserId();

        try {
            // Convert ₹500.00 into 50000 paise.
            long amountInPaise = amount
                    .setScale(2, RoundingMode.UNNECESSARY)
                    .multiply(new BigDecimal("100"))
                    .longValueExact();

            RazorpayClient client =
                    new RazorpayClient(keyId, keySecret);

            String receipt = "navtech_" +
                    UUID.randomUUID().toString().replace("-", "");

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", receipt);

            JSONObject notes = new JSONObject();
            notes.put("userId", userId.toString());
            notes.put("purpose", "Wallet top-up");

            orderRequest.put("notes", notes);

            Order razorpayOrder =
                    client.orders.create(orderRequest);

            String razorpayOrderId =
                    razorpayOrder.get("id").toString();

            // Save our own record against the authenticated user.
            WalletPaymentOrder paymentOrder =
                    new WalletPaymentOrder();

            paymentOrder.setUserId(userId);
            paymentOrder.setAmount(amount);
            paymentOrder.setCurrency("INR");
            paymentOrder.setRazorpayOrderId(razorpayOrderId);
            paymentOrder.setReceipt(receipt);
            paymentOrder.setStatus(PaymentStatus.CREATED);
            paymentOrder.setCreatedAt(
                    java.time.LocalDateTime.now()
            );

            paymentRepository.save(paymentOrder);

            return new CreatePaymentOrderResponse(
                    keyId,
                    razorpayOrderId,
                    amountInPaise,
                    "INR",
                    "NavTech Wallet",
                    "Wallet top-up"
            );

        } catch (RazorpayException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to create Razorpay payment order",
                    ex
            );
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter an amount with at most two decimal places",
                    ex
            );
        }
    }

    public VerifyPaymentResponse verifyPayment(VerifyPaymentRequest request) {

        Long userId = securityUtil.getCurrentUserId();

        try {
            // Always load the order from our database.
            WalletPaymentOrder savedOrder = paymentOrderRepository
                    .findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Payment order not found"));

            // Ensure the authenticated user owns this order.
            if (!savedOrder.getUserId().equals(userId)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "You cannot verify another user's order");
            }

            // A repeated request for the same completed payment is safe.
            if (savedOrder.getStatus().name().equals("PAID")) {
                if (!request.getRazorpayPaymentId()
                        .equals(savedOrder.getRazorpayPaymentId())) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Order already paid");
                }

                BigDecimal balance = getCurrentWalletBalance(userId);

                return new VerifyPaymentResponse(
                        "SUCCESS",
                        "Payment was already verified and wallet was credited",
                        request.getRazorpayPaymentId(),
                        balance);
            }

            // Build signature data using the order ID stored in our database,
            // not an untrusted order ID supplied by the browser.
            JSONObject signatureData = new JSONObject();
            signatureData.put("razorpay_order_id", savedOrder.getRazorpayOrderId());
            signatureData.put("razorpay_payment_id", request.getRazorpayPaymentId());
            signatureData.put("razorpay_signature", request.getRazorpaySignature());

            boolean signatureValid =
                    Utils.verifyPaymentSignature(signatureData, keySecret);

            if (!signatureValid) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid Razorpay payment signature");
            }

            // Fetch payment details directly from Razorpay.
            RazorpayClient razorpayClient =
                    new RazorpayClient(keyId, keySecret);

            Payment payment =
                    razorpayClient.payments.fetch(request.getRazorpayPaymentId());

            String razorpayOrderId = payment.get("order_id");
            String paymentStatus = payment.get("status");
            String currency = payment.get("currency");

            Number paymentAmount = payment.get("amount");
            int amountInPaise = paymentAmount.intValue();

            int expectedAmountInPaise = savedOrder.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.UNNECESSARY)
                    .intValueExact();

            if (!savedOrder.getRazorpayOrderId().equals(razorpayOrderId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Payment does not match the order");
            }

            if (amountInPaise != expectedAmountInPaise) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Payment amount mismatch");
            }

            if (!"INR".equals(currency) || !"INR".equals(savedOrder.getCurrency())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Payment currency mismatch");
            }

            // Only captured payments can be credited.
            if (!"captured".equals(paymentStatus)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment is not captured yet. Wallet has not been credited.");
            }

            BigDecimal verifiedAmount = savedOrder.getAmount();

            BigDecimal newBalance = paymentCreditService.creditWallet(
                    savedOrder.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    userId,
                    verifiedAmount);

            return new VerifyPaymentResponse(
                    "SUCCESS",
                    "Payment verified and wallet credited successfully",
                    request.getRazorpayPaymentId(),
                    newBalance);

        } catch (RazorpayException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to verify payment with Razorpay",
                    e);
        }
    }

    private BigDecimal getCurrentWalletBalance(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Wallet not found"))
                .getBalance();
    }
}
