package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MovieDto {
    private Integer movie_id;
    private String title;
    private boolean major_studio;
    private LocalDate release_date;
    private int length_minutes;
    private Integer original_language_id;
}
