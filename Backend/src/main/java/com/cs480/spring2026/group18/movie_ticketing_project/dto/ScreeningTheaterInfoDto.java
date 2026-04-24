package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ScreeningTheaterInfoDto extends ScreeningDto{
    private int occupancy;
    @JsonProperty("is3d")
    private boolean is3d;
    private boolean hasFancySound;

    public ScreeningTheaterInfoDto(
            int screeningId,
            int theaterId,
            int movieId,
            LocalDate date,
            LocalTime time,
            int occupancy,
            boolean is3d,
            boolean hasFancySound
    ){
        super(screeningId, theaterId, movieId, date, time);
        this.occupancy = occupancy;
        this.is3d = is3d;
        this.hasFancySound = hasFancySound;
    }
}
