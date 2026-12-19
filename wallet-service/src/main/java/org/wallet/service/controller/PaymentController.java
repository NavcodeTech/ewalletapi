package org.wallet.service.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.wallet.service.dto.CreatePaymentOrderRequest;
import org.wallet.service.dto.CreatePaymentOrderResponse;
import org.wallet.service.dto.VerifyPaymentRequest;
import org.wallet.service.dto.VerifyPaymentResponse;
import org.wallet.service.helper.PaymentService;

@RestController
@RequestMapping("/wallet-service/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatePaymentOrderResponse createOrder(
            @Valid @RequestBody CreatePaymentOrderRequest request) {

        return paymentService.createOrder(request);
    }

    @PostMapping("/verify")
    public VerifyPaymentResponse verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request) {

        return paymentService.verifyPayment(request);
    }
}
