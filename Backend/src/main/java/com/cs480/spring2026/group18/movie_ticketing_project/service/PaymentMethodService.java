package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PaymentMethodDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.PaymentMethodRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentMethodService {
    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    public List<PaymentMethodDto> getMyPaymentMethods(String email) {
        return paymentMethodRepository.getByEmail(email);
    }

    public void addPaymentMethod(String email, PaymentMethodDto dto) {
        if (dto.getCardNumber() == null || dto.getCardNumber().length() != 16) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (!dto.getCardNumber().matches("\\d+")) {
            throw new IllegalArgumentException("Card number must contain only digits.");
        }
        if (!"credit".equalsIgnoreCase(dto.getPaymentType()) && !"debit".equalsIgnoreCase(dto.getPaymentType())) {
            throw new IllegalArgumentException("Payment type must be 'credit' or 'debit'.");
        }
        if ("credit".equalsIgnoreCase(dto.getPaymentType()) && (dto.getBillingAddress() == null || dto.getBillingAddress().isBlank())) {
            throw new IllegalArgumentException("Credit cards require a billing address.");
        }
        if (paymentMethodRepository.existsByCardNumber(dto.getCardNumber())) {
            throw new IllegalArgumentException("A card with this number already exists.");
        }
        if ("debit".equalsIgnoreCase(dto.getPaymentType())) {
            dto.setBillingAddress(null);
        }
        paymentMethodRepository.add(email, dto);
    }

    public void deletePaymentMethod(String cardNumber, String email) {
        if (!paymentMethodRepository.existsByCardNumberAndEmail(cardNumber, email)) {
            throw new IllegalArgumentException("Card not found.");
        }
        paymentMethodRepository.delete(cardNumber, email);
    }

    public void updateBillingAddress(String cardNumber, String email, String billingAddress) {
        if (!paymentMethodRepository.existsByCardNumberAndEmail(cardNumber, email)) {
            throw new IllegalArgumentException("Card not found.");
        }
        if (billingAddress == null || billingAddress.isBlank()) {
            throw new IllegalArgumentException("Billing address cannot be empty.");
        }
        paymentMethodRepository.updateBillingAddress(cardNumber, email, billingAddress);
    }
}
