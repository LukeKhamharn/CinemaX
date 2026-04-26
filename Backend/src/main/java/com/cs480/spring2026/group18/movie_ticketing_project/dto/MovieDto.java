package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MovieDto {
    private Integer movieId;
    private String title;
    private boolean majorStudio;
    private LocalDate releaseDate;
    private int lengthMinutes;
    private Integer originalLanguageId;
}
