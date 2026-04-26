package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieCastDto;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

public class MovieCastRepository {
    protected JdbcTemplate jdbcTemplate;

    protected MovieCastRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    protected List<MovieCastDto> getMovieCastByMovieId(String query, int movieId) {
        return jdbcTemplate.query(query, (rs, rowNum) -> new MovieCastDto(
                rs.getInt("movie_id"),
                rs.getInt("person_id"),
                rs.getString("name")
        ), movieId);
    }
}
