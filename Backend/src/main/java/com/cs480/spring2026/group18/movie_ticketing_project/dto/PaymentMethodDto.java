package com.cs480.spring2026.group18.movie_ticketing_project.dto;

public class PaymentMethodDto {
    private String cardNumber;
    private String paymentType; // "credit" or "debit"
    private String billingAddress; // null for debit cards

    public PaymentMethodDto() {}

    public PaymentMethodDto(String cardNumber, String paymentType, String billingAddress) {
        this.cardNumber = cardNumber;
        this.paymentType = paymentType;
        this.billingAddress = billingAddress;
    }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getBillingAddress() { return billingAddress; }
    public void setBillingAddress(String billingAddress) { this.billingAddress = billingAddress; }
}
