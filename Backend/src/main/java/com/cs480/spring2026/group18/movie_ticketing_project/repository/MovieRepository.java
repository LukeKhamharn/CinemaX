package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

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
                rs.getDate("release_date").toLocalDate(),
                rs.getInt("length_minutes"),
                rs.getInt("original_language_id")
        ));
    }

    public Optional<MovieDto> getMovieById(Integer movieId) {
        String query = "select * from movie where movie_id = ?";
        List<MovieDto> movies = jdbcTemplate.query(query, (rs, rowNum) -> new MovieDto(
                rs.getInt("movie_id"),
                rs.getString("title"),
                rs.getBoolean("major_studio"),
                rs.getDate("release_date").toLocalDate(),
                rs.getInt("length_minutes"),
                rs.getInt("original_language_id")
        ), movieId);
        return movies.stream().findFirst();
    }

    public List<MovieDto> getMoviesWithTitleOrDateOrTime(String title, LocalDate date, LocalTime time){
        StringBuilder query = new StringBuilder("""
            select distinct movie.movie_id, title, major_studio, release_date, length_minutes, original_language_id from movie
            join screening on movie.movie_id = screening.movie_id
            where 1=1
            """
        );
        List<Object> params = new java.util.ArrayList<>();
        if(title != null){
            query.append(" and title ilike ?");
            title = "%" + title + "%";
            params.add(title);
        }
        if(date != null){
            query.append(" and date = ?");
            params.add(date);
        }
        if(time != null){
            query.append(" and time >= ?");
            params.add(time);
        }
        return jdbcTemplate.query(query.toString(), (rs, rowNum) -> new MovieDto(
                rs.getInt("movie_id"),
                rs.getString("title"),
                rs.getBoolean("major_studio"),
                rs.getDate("release_date").toLocalDate(),
                rs.getInt("length_minutes"),
                rs.getInt("original_language_id")
        ),  params.toArray());
    }

    public String getMovieOriginalLanguageName(Integer movieId){
        String query = """
                select name from movie
                join language on movie.original_language_id = language.language_id
                where movie.movie_id = ?
                """;
        return jdbcTemplate.queryForObject(query, String.class, movieId);
    }

    public int getMovieLengthById(Integer movieId) {
        Integer length = jdbcTemplate.queryForObject(
            "SELECT length_minutes FROM movie WHERE movie_id = ?", Integer.class, movieId);
        return length != null ? length : 0;
    }

    public List<String> getMovieLanguageNames(Integer movieId){
        String query = """
                select name from movie
                join movie_language on movie.movie_id = movie_language.movie_id
                join language on movie_language.language_id = language.language_id
                where movie.movie_id = ?
        """;
        return jdbcTemplate.query(query, (rs, rowNum) -> rs.getString("name"), movieId);
    }
}
