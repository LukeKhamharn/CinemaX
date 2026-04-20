package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieDto;
import lombok.NonNull;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MovieRepository {
    JdbcTemplate jdbcTemplate;

    public MovieRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;

    }

    public List<MovieDto> getMovies(){
        String query = "select * from movie";
        return jdbcTemplate.query(query, (rs, rowNum) -> new MovieDto(
                rs.getInt("movie_id"),
                rs.getString("title"),
                rs.getBoolean("major_studio"),
                rs.getObject("release_date", java.time.LocalDate.class),
                rs.getInt("length_minutes"),
                rs.getInt("original_language_id")
        ));
    }
}
