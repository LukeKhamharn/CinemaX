package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.*;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScreeningService {
    private final ScreeningRepository screeningRepository;
    private final TicketRepository ticketRepository;
    private final MovieRepository movieRepository;
    private final MovieDirectorRepository movieDirectorRepository;
    private final MovieProducerRepository movieProducerRepository;
    private final MovieWriterRepository movieWriterRepository;
    private final MovieActorRepository movieActorRepository;

    public ScreeningService(
            ScreeningRepository screeningRepository,
            TicketRepository ticketRepository,
            MovieRepository movieRepository,
            MovieDirectorRepository movieDirectorRepository,
            MovieProducerRepository movieProducerRepository,
            MovieWriterRepository movieWriterRepository,
            MovieActorRepository movieActorRepository
            ) {
        this.screeningRepository = screeningRepository;
        this.ticketRepository = ticketRepository;
        this.movieRepository = movieRepository;
        this.movieDirectorRepository = movieDirectorRepository;
        this.movieProducerRepository = movieProducerRepository;
        this.movieWriterRepository = movieWriterRepository;
        this.movieActorRepository = movieActorRepository;
    }

    public List<ScreeningTitleDto> getAllScreenings() {
        return screeningRepository.getAllScreenings();
    }

    private static final LocalTime OPENING_TIME = LocalTime.of(10, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(23, 0);

    @Transactional
    public void addScreening(ScreeningDto screeningDto) {
        LocalTime screeningTime = screeningDto.getTime();
        if (screeningTime.isBefore(OPENING_TIME)) {
            throw new IllegalArgumentException("Screenings cannot start before opening time (10:00 AM).");
        }
        int movieLength = movieRepository.getMovieLengthById(screeningDto.getMovieId());
        LocalTime screeningEnd = screeningTime.plusMinutes(movieLength);
        if (screeningEnd.isAfter(CLOSING_TIME)) {
            throw new IllegalArgumentException("Screening would end after closing time (11:00 PM).");
        }
        if (screeningRepository.hasOverlappingScreening(screeningDto.getTheaterId(), screeningDto.getDate(), screeningTime, movieLength)) {
            throw new IllegalArgumentException("This screening overlaps with an existing screening in the same theater.");
        }
        screeningRepository.addScreening(screeningDto);
        Integer screening_id = screeningRepository.getScreeningIdByMovieIdAndTheaterIdAndDateAndTime(screeningDto.getMovieId(), screeningDto.getTheaterId(), screeningDto.getDate(), screeningDto.getTime());
        ticketRepository.addTicket(screening_id);
    }

    public List<LocalDateTime> takenScreeningTimes(LocalDate date, int theater_id) {
        return  screeningRepository.takenScreeningTimes(date, theater_id);
    }

    public List<MovieSearchResultDto> searchScreenings(String title, LocalDate date, LocalTime timeStart) {
        // Get all movies containing the given title
        List<MovieSearchResultDto> results = new ArrayList<>();
        List<MovieDto> movies = movieRepository.getMoviesWithTitleOrDateOrTime(title, date, timeStart);
        // For each movie create a MovieSearchResultDto
        for (MovieDto movieDto : movies) {
            MovieSearchResultDto movieSearchResultDto = new MovieSearchResultDto();
            Integer  movie_id = movieDto.getMovieId();
            String movieTitle = movieDto.getTitle();

            // If we do not get any screenings then there is no point in continuing
            List<ScreeningTheaterTicketsDto> screenings = screeningRepository.searchScreenings(movieTitle, date, timeStart);
            if(screenings.isEmpty()) {
                continue;
            }
            movieSearchResultDto.setScreenings(screenings);

            // Move everything from MovieDto into MovieSearchResultDto
            movieSearchResultDto.setMovieId(movieDto.getMovieId());
            movieSearchResultDto.setTitle(movieDto.getTitle());
            movieSearchResultDto.setMajorStudio(movieDto.isMajorStudio());
            movieSearchResultDto.setReleaseDate(movieDto.getReleaseDate());
            movieSearchResultDto.setLengthMinutes(movieDto.getLengthMinutes());
            movieSearchResultDto.setOriginalLanguageId(movieDto.getOriginalLanguageId());

            // Get original language name and set it in MovieSearchResultDto
            String originalLanguageName = movieRepository.getMovieOriginalLanguageName(movie_id);
            movieSearchResultDto.setOriginalLanguage(originalLanguageName);

            // Get all available languages for the movie
            List<String> availableLanguages = movieRepository.getMovieLanguageNames(movie_id);
            movieSearchResultDto.setAvailableLanguages(availableLanguages);

            // Get all movie director
            List<MovieCastDto> directors = movieDirectorRepository.getMovieDirectorByMovieId(movie_id);
            movieSearchResultDto.setDirectors(directors);

            // Get all movie producer
            List<MovieCastDto> producers = movieProducerRepository.getMovieProducerByMovieId(movie_id);
            movieSearchResultDto.setProducers(producers);

            // Get all movie writer
            List<MovieCastDto> writers = movieWriterRepository.getMovieWriterByMovieId(movie_id);
            movieSearchResultDto.setWriters(writers);

            // Get all movie actor
            List<MovieActorDto> actors = movieActorRepository.getMovieActorByMovieId(movie_id);
            movieSearchResultDto.setActors(actors);

            results.add(movieSearchResultDto);
        }
        return results;
    }

    public List<ScreeningTheaterTicketsDto> getScreeningsByMovieId(int movieId) {
        return screeningRepository.searchScreeningsByMovieId(movieId);
    }

    public MovieSearchResultDto getMovieDetailsById(int movieId) {
        MovieDto movieDto = movieRepository.getMovieById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found."));

        MovieSearchResultDto movieSearchResultDto = new MovieSearchResultDto();
        movieSearchResultDto.setMovieId(movieDto.getMovieId());
        movieSearchResultDto.setTitle(movieDto.getTitle());
        movieSearchResultDto.setMajorStudio(movieDto.isMajorStudio());
        movieSearchResultDto.setReleaseDate(movieDto.getReleaseDate());
        movieSearchResultDto.setLengthMinutes(movieDto.getLengthMinutes());
        movieSearchResultDto.setOriginalLanguageId(movieDto.getOriginalLanguageId());
        movieSearchResultDto.setOriginalLanguage(movieRepository.getMovieOriginalLanguageName(movieId));
        movieSearchResultDto.setAvailableLanguages(movieRepository.getMovieLanguageNames(movieId));
        movieSearchResultDto.setDirectors(movieDirectorRepository.getMovieDirectorByMovieId(movieId));
        movieSearchResultDto.setProducers(movieProducerRepository.getMovieProducerByMovieId(movieId));
        movieSearchResultDto.setWriters(movieWriterRepository.getMovieWriterByMovieId(movieId));
        movieSearchResultDto.setActors(movieActorRepository.getMovieActorByMovieId(movieId));
        movieSearchResultDto.setScreenings(screeningRepository.searchScreeningsByMovieId(movieId));
        return movieSearchResultDto;
    }

}
