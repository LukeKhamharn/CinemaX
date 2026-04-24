package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieActorDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieCastDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MovieActorRepository {
    private final JdbcTemplate jdbcTemplate;

    public MovieActorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate =  jdbcTemplate;
    }

    public List<MovieActorDto> getMovieActorByMovieId(int movieId) {
        String query = """
            select movie_id, movie_actor.person_id, character_name, name
            from movie_actor
            join person on movie_actor.person_id = person.person_id
            where movie_id = ?""";
        return jdbcTemplate.query(query, (rs, rowNum) -> new MovieActorDto(
                rs.getInt("movie_id"),
                rs.getInt("person_id"),
                rs.getString("name"),
                rs.getString("character_name")
        ),  movieId);
    }
}
