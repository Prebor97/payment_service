package com.app.ticket.payment_service.service;

import com.app.ticket.payment_service.dtos.PaymentRequest;
import com.app.ticket.payment_service.dtos.PaymentResponseDto;
import com.app.ticket.payment_service.dtos.PaymentStatusDto;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import com.ticket.app.eventdto.PaymentDto;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    @Value("${stripe.publishable-key}")
    private String publishableKey;

    @Value("${stripe.secret-key}")
    private String secretKey;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }
    public PaymentResponseDto createPaymentIntent(PaymentRequest request) throws StripeException {
        if (request.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (request.getCurrency() == null || request.getCurrency().isEmpty()) {
            throw new IllegalArgumentException("Currency is required");
        }
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(request.getAmount())
                .setCurrency(request.getCurrency())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build())
                .build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);
        return new PaymentResponseDto(paymentIntent.getClientSecret(), publishableKey);
    }

    public String sendStatus(PaymentStatusDto statusDto) {
            PaymentDto paymentDto = new PaymentDto();
            paymentDto.setUserId(statusDto.getUserId());
            paymentDto.setStatus(statusDto.getStatus());
            paymentDto.setName(statusDto.getName());
            paymentDto.setEventId(statusDto.getEventId());
            paymentDto.setEventName(statusDto.getEventName());
            paymentDto.setTicketId(statusDto.getTicketId());
            paymentDto.setAmount(statusDto.getAmount());
            paymentDto.setPaymentMethod(statusDto.getPaymentMethod());
            kafkaTemplate.send("payment-recon-topic", paymentDto);
            return "Payment information sent";
    }
}
