package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PurchasedTicketDto {
    private int saleId;
    private int screeningId;
    private String movieTitle;
    private LocalDate date;
    private LocalTime time;
    private int theaterId;
    private int purchaseQuantity;
    private BigDecimal pricePerTicket;
    private BigDecimal totalPrice;
}
