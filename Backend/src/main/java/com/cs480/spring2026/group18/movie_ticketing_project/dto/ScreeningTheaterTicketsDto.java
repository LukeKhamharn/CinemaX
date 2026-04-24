package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ScreeningTheaterTicketsDto extends ScreeningTheaterInfoDto {
    private int availableSeats;
    private BigDecimal pricePerTicket;

    public ScreeningTheaterTicketsDto(
            int screeningId,
            int theaterId,
            int movieId,
            LocalDate date,
            LocalTime time,
            int occupancy,
            boolean is3d,
            boolean has_fancy_sound,
            int availableSeats,
            BigDecimal pricePerTicket
    ) {
        super(screeningId, theaterId, movieId, date, time, occupancy, is3d, has_fancy_sound);
        this.availableSeats = availableSeats;
        this.pricePerTicket = pricePerTicket;
    }
}
