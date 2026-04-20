package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningInfoDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ScreeningRepository {
    private final JdbcTemplate jdbcTemplate;
    public ScreeningRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addScreening(ScreeningDto screeningDto) {
        String query = "insert into screening (theater_id, movie_id, date, time) values (?, ?, ?, ?)";
        this.jdbcTemplate.update(query, screeningDto.getTheater_id(), screeningDto.getMovie_id(), screeningDto.getDate(), screeningDto.getTime());
    }

    public List<LocalDateTime> takenScreeningTimes(LocalDate date, int theaterId) {
        String query = "select date, time from screening where date = ? and theater_id = ?";
        return jdbcTemplate.query(query, (rs, rowNum) -> {
            LocalDate screeningDate = rs.getObject("date", LocalDate.class);
            LocalTime screeningTime = rs.getObject("time", LocalTime.class);
            return LocalDateTime.of(screeningDate, screeningTime);
        }, date, theaterId);
    }

    public List<ScreeningInfoDto> getAllScreenings() {
        String query = "select * from screening join movie on screening.movie_id = movie.movie_id";
        return jdbcTemplate.query(query, (rs, rowNum) ->
            new ScreeningInfoDto(
                    rs.getInt("screening_id"),
                    rs.getInt("theater_id"),
                    rs.getInt("movie_id"),
                    rs.getDate("date").toLocalDate(),
                    rs.getTime("time").toLocalTime(),
                    rs.getString("title")
        ));
    }
}
