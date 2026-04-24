package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ScreeningDto {
    private Integer screeningId;
    private Integer theaterId;
    private Integer movieId;
    private LocalDate date;
    private LocalTime time;
}
