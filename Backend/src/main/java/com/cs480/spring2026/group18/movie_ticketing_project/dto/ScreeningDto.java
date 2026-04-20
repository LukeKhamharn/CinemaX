package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ScreeningDto {
    private Integer screening_id;
    private Integer theater_id;
    private Integer movie_id;
    private LocalDate date;
    private LocalTime time;
}
