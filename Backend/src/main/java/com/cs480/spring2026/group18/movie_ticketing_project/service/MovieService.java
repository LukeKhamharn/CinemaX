package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public List<MovieDto> getMovies(){
        return movieRepository.getMovies();
    }
}
