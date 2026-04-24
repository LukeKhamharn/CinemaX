package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MovieSearchResultDto extends MovieDto{
    private String originalLanguageName;
    private List<String> availableLanguageNames;
    private List<MovieCastDto> directors;
    private List<MovieCastDto> writers;
    private List<MovieCastDto> producers;
    private List<MovieActorDto> actors;
    private List<ScreeningTheaterTicketsDto> screenings;

    public MovieSearchResultDto() {}

    public MovieSearchResultDto(
            int movieId,
            String title,
            boolean majorStudio,
            LocalDate releaseDate,
            int lengthMinutes,
            String originalLanguageName,
            List<String> availableLanguageNames,
            List<MovieCastDto> directors,
            List<MovieCastDto> writers,
            List<MovieCastDto> producers,
            List<MovieActorDto> actors,
            List<ScreeningTheaterTicketsDto> screenings) {
        super(movieId, title, majorStudio, releaseDate, lengthMinutes, null);
        this.originalLanguageName = originalLanguageName;
        this.availableLanguageNames = availableLanguageNames;
        this.directors = directors;
        this.writers = writers;
        this.producers = producers;
        this.actors = actors;
        this.screenings = screenings;
    }
}
