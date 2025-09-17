package com.app.ticket.payment_service.dtos;

public class PaymentRequest {
    private String currency;
    private Long amount;

    public PaymentRequest() {
    }

    public PaymentRequest(String currency, Long amount) {
        this.currency = currency;
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }
}
