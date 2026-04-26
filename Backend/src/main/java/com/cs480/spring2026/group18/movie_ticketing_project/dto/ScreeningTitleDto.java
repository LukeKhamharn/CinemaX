package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ScreeningTitleDto extends ScreeningDto{
    private String movieTitle;

    public ScreeningTitleDto(Integer screening_id, Integer theater_id, Integer movie_id, LocalDate date, LocalTime time, String movieTitle) {
        super(screening_id, theater_id, movie_id, date, time);
        this.movieTitle = movieTitle;
    }
}
