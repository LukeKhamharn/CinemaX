package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieCastDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MovieProducerRepository extends MovieCastRepository {
    public MovieProducerRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }

    public List<MovieCastDto> getMovieProducerByMovieId(int movieId) {
        String query = """
            select movie_id, movie_producer.person_id, name
            from movie_producer
            join person on movie_producer.person_id = person.person_id
            where movie_id = ?""";
        return getMovieCastByMovieId(query, movieId);
    }
}
