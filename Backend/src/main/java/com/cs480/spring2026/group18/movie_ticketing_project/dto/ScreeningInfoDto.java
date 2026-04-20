package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ScreeningInfoDto extends ScreeningDto{
    private String movie_title;

    public ScreeningInfoDto(Integer screening_id, Integer theater_id, Integer movie_id, LocalDate date, LocalTime time, String movie_title) {
        super(screening_id, theater_id, movie_id, date, time);
        this.movie_title = movie_title;
    }
}
