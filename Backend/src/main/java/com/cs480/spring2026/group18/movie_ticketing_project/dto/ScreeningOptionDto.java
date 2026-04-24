package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class ScreeningOptionDto {
    private int screeningId;
    private int theaterId;
    private LocalDate date;
    private LocalTime time;
    private boolean is3d;
    private boolean hasFancySound;
    private int availableSeats;
    private double pricePerTicket;

    public ScreeningOptionDto() {}

    public ScreeningOptionDto(int screeningId, int theaterId, LocalDate date, LocalTime time,
                               boolean is3d, boolean hasFancySound, int availableSeats, double pricePerTicket) {
        this.screeningId = screeningId;
        this.theaterId = theaterId;
        this.date = date;
        this.time = time;
        this.is3d = is3d;
        this.hasFancySound = hasFancySound;
        this.availableSeats = availableSeats;
        this.pricePerTicket = pricePerTicket;
    }

    public int getScreeningId() { return screeningId; }
    public int getTheaterId() { return theaterId; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public boolean isIs3d() { return is3d; }
    public boolean isHasFancySound() { return hasFancySound; }
    public int getAvailableSeats() { return availableSeats; }
    public double getPricePerTicket() { return pricePerTicket; }
}
