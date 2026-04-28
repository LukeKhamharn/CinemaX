package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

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

    public PurchasedTicketDto(
            int saleId,
            int screeningId,
            String movieTitle,
            LocalDate date,
            LocalTime time,
            int theaterId,
            int purchaseQuantity,
            BigDecimal pricePerTicket,
            BigDecimal totalPrice
    ) {
        this.saleId = saleId;
        this.screeningId = screeningId;
        this.movieTitle = movieTitle;
        this.date = date;
        this.time = time;
        this.theaterId = theaterId;
        this.purchaseQuantity = purchaseQuantity;
        this.pricePerTicket = pricePerTicket;
        this.totalPrice = totalPrice;
    }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public int getScreeningId() { return screeningId; }
    public void setScreeningId(int screeningId) { this.screeningId = screeningId; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public int getTheaterId() { return theaterId; }
    public void setTheaterId(int theaterId) { this.theaterId = theaterId; }

    public int getPurchaseQuantity() { return purchaseQuantity; }
    public void setPurchaseQuantity(int purchaseQuantity) { this.purchaseQuantity = purchaseQuantity; }

    public BigDecimal getPricePerTicket() { return pricePerTicket; }
    public void setPricePerTicket(BigDecimal pricePerTicket) { this.pricePerTicket = pricePerTicket; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}
