package com.app.ticket.payment_service.controller;

import com.app.ticket.payment_service.dtos.PaymentRequest;
import com.app.ticket.payment_service.dtos.PaymentResponseDto;
import com.app.ticket.payment_service.dtos.PaymentStatusDto;
import com.app.ticket.payment_service.service.PaymentService;
import com.stripe.exception.StripeException;
import com.ticket.app.eventdto.PaymentDto;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-intent")
    public ResponseEntity<PaymentResponseDto> createIntent(@RequestBody PaymentRequest paymentRequest) throws StripeException {
        return ResponseEntity.ok(paymentService.createPaymentIntent(paymentRequest));
    }

    @PostMapping("/send-status")
    public ResponseEntity<String> sendStatus(@RequestBody PaymentStatusDto statusDto){
        return ResponseEntity.ok(paymentService.sendStatus(statusDto));
    }
}
