package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PaymentMethodDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.PaymentMethodService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentMethodController {
    private final PaymentMethodService paymentMethodService;

    public PaymentMethodController(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
    }

    @GetMapping("/my-cards")
    public List<PaymentMethodDto> getMyCards(Authentication authentication) {
        return paymentMethodService.getMyPaymentMethods(authentication.getName());
    }

    @PostMapping("/add")
    public ResponseEntity<String> addCard(@RequestBody PaymentMethodDto dto, Authentication authentication) {
        try {
            paymentMethodService.addPaymentMethod(authentication.getName(), dto);
            return ResponseEntity.status(HttpStatus.CREATED).body("Card added successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{cardNumber}")
    public ResponseEntity<String> deleteCard(@PathVariable String cardNumber, Authentication authentication) {
        try {
            paymentMethodService.deletePaymentMethod(cardNumber, authentication.getName());
            return ResponseEntity.ok("Card deleted successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{cardNumber}")
    public ResponseEntity<String> updateBillingAddress(
            @PathVariable String cardNumber,
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        try {
            paymentMethodService.updateBillingAddress(cardNumber, authentication.getName(), body.get("billingAddress"));
            return ResponseEntity.ok("Billing address updated.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
