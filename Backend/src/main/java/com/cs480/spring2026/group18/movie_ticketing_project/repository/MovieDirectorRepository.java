package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieCastDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MovieDirectorRepository extends MovieCastRepository {

    protected MovieDirectorRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
    }

    public List<MovieCastDto> getMovieDirectorByMovieId(int movieId) {
        String query = """
            select movie_id, movie_director.person_id, name
            from movie_director
            join person on movie_director.person_id = person.person_id
            where movie_id = ?""";
        return getMovieCastByMovieId(query, movieId);
    }
}
