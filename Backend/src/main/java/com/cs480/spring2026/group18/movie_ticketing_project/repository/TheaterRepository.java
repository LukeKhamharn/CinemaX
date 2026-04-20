package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.TheaterDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TheaterRepository {
    JdbcTemplate jdbcTemplate;

    public TheaterRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TheaterDto> getAllTheaters(){
        String query = "select * from theater";
        return jdbcTemplate.query(query, (rs, rowNum) -> new TheaterDto(
                rs.getInt("theater_id"),
                rs.getInt("occupancy"),
                rs.getBoolean("is_3d"),
                rs.getBoolean("has_fancy_sound")
        ));
    }
}
