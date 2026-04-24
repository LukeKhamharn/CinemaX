package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import java.time.LocalDate;
import java.util.List;

public class MovieSearchResultDto {
    private int movieId;
    private String title;
    private boolean majorStudio;
    private LocalDate releaseDate;
    private int lengthMinutes;
    private String originalLanguage;
    private List<String> availableLanguages;
    private List<String> directors;
    private List<String> writers;
    private List<String> producers;
    private List<ActorDto> actors;
    private List<ScreeningOptionDto> screenings;

    public MovieSearchResultDto() {}

    public MovieSearchResultDto(int movieId, String title, boolean majorStudio,
                                 LocalDate releaseDate, int lengthMinutes, List<ScreeningOptionDto> screenings) {
        this.movieId = movieId;
        this.title = title;
        this.majorStudio = majorStudio;
        this.releaseDate = releaseDate;
        this.lengthMinutes = lengthMinutes;
        this.screenings = screenings;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public boolean isMajorStudio() { return majorStudio; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public int getLengthMinutes() { return lengthMinutes; }
    public String getOriginalLanguage() { return originalLanguage; }
    public void setOriginalLanguage(String originalLanguage) { this.originalLanguage = originalLanguage; }
    public List<String> getAvailableLanguages() { return availableLanguages; }
    public void setAvailableLanguages(List<String> availableLanguages) { this.availableLanguages = availableLanguages; }
    public List<String> getDirectors() { return directors; }
    public void setDirectors(List<String> directors) { this.directors = directors; }
    public List<String> getWriters() { return writers; }
    public void setWriters(List<String> writers) { this.writers = writers; }
    public List<String> getProducers() { return producers; }
    public void setProducers(List<String> producers) { this.producers = producers; }
    public List<ActorDto> getActors() { return actors; }
    public void setActors(List<ActorDto> actors) { this.actors = actors; }
    public List<ScreeningOptionDto> getScreenings() { return screenings; }
    public void setScreenings(List<ScreeningOptionDto> screenings) { this.screenings = screenings; }
}
