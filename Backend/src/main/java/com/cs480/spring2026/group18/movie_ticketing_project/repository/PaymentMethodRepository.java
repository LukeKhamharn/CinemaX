package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PaymentMethodDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PaymentMethodRepository {
    private final JdbcTemplate jdbcTemplate;

    public PaymentMethodRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PaymentMethodDto> getByEmail(String email) {
        String query = "SELECT card_number, payment_type, billing_address FROM payment_method WHERE email = ?";
        return jdbcTemplate.query(query,
                (rs, rowNum) -> new PaymentMethodDto(
                        rs.getString("card_number"),
                        rs.getString("payment_type"),
                        rs.getString("billing_address")),
                email);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean existsByCardNumberAndEmail(String cardNumber, String email) {
        String query = "SELECT COUNT(*) FROM payment_method WHERE card_number = ? AND email = ?";
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, cardNumber, email);
        return count != null && count > 0;
    }

    public boolean existsByCardNumber(String cardNumber) {
        String query = "SELECT COUNT(*) FROM payment_method WHERE card_number = ?";
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, cardNumber);
        return count != null && count > 0;
    }

    public void add(String email, PaymentMethodDto dto) {
        String query = "INSERT INTO payment_method (card_number, email, payment_type, billing_address) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(query, dto.getCardNumber(), email, dto.getPaymentType(), dto.getBillingAddress());
    }

    public void delete(String cardNumber, String email) {
        String query = "DELETE FROM payment_method WHERE card_number = ? AND email = ?";
        jdbcTemplate.update(query, cardNumber, email);
    }

    public void updateBillingAddress(String cardNumber, String email, String billingAddress) {
        String query = "UPDATE payment_method SET billing_address = ? WHERE card_number = ? AND email = ?";
        jdbcTemplate.update(query, billingAddress, cardNumber, email);
    }
}
