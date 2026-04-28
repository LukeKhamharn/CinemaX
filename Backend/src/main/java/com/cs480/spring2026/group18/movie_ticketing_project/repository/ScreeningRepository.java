package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningTheaterInfoDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningTheaterTicketsDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningTitleDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ScreeningRepository {
    private final JdbcTemplate jdbcTemplate;
    public ScreeningRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addScreening(ScreeningDto screeningDto) {
        String query = "insert into screening (theater_id, movie_id, date, time) values (?, ?, ?, ?)";
        this.jdbcTemplate.update(query, screeningDto.getTheaterId(), screeningDto.getMovieId(), screeningDto.getDate(), screeningDto.getTime());
    }

    public List<ScreeningTitleDto> getAllScreenings() {
        String query = "select * from screening join movie on screening.movie_id = movie.movie_id";
        return jdbcTemplate.query(query, (rs, rowNum) ->
            new ScreeningTitleDto(
                    rs.getInt("screening_id"),
                    rs.getInt("theater_id"),
                    rs.getInt("movie_id"),
                    rs.getDate("date").toLocalDate(),
                    rs.getTime("time").toLocalTime(),
                    rs.getString("title")
        ));
    }

    public Integer getScreeningIdByMovieIdAndTheaterIdAndDateAndTime(Integer movieId, Integer theaterId, LocalDate date, LocalTime time) {
        String query = """
                select screening_id from screening
                where
                    movie_id = ? and
                    theater_id = ? and
                    date = ? and
                    time = ?
                """;
        return jdbcTemplate.queryForObject(query, Integer.class, movieId, theaterId, date, time);
    }

    public List<LocalDateTime> takenScreeningTimes(LocalDate date, int theaterId) {
        String query = "select date, time from screening where date = ? and theater_id = ?";
        return jdbcTemplate.query(query, (rs, rowNum) -> {
            LocalDate screeningDate = rs.getObject("date", LocalDate.class);
            LocalTime screeningTime = rs.getObject("time", LocalTime.class);
            return LocalDateTime.of(screeningDate, screeningTime);
        }, date, theaterId);
    }

    public List<ScreeningTheaterTicketsDto> searchScreenings(String title, LocalDate date, LocalTime timeStart) {
        StringBuilder sql = new StringBuilder("""
            select
                screening.screening_id,
                theater.theater_id,
                movie.movie_id,
                date,
                time,
                occupancy,
                is_3d,
                has_fancy_sound,
                theater.occupancy -
                    coalesce((select sum(ts.purchase_quantity)
                              from ticket_sale as ts
                                       join ticket as t on ts.ticket_id = t.ticket_id
                              where t.screening_id = screening.screening_id)
                    , 0) as available_seats,
                round(
                    case
                        -- If over 2 years old: 40% discount (multiply by 0.6)
                        when movie.release_date < (CURRENT_DATE - INTERVAL '24 months') then
                            (15
                             + (case when theater.is_3d then 5 else 0 end)
                             + (case when theater.has_fancy_sound then 3 else 0 end)
                             + (case when movie.major_studio then 3 else 0 end)
                            ) * 0.6
                        -- If over 2 months old: 20% discount (multiply by 0.8)
                        when movie.release_date < (CURRENT_DATE - INTERVAL '2 months') then
                            (15
                             + (case when theater.is_3d then 5 else 0 end)
                             + (case when theater.has_fancy_sound then 3 else 0 end)
                             + (case when movie.major_studio then 3 else 0 end)
                            ) * 0.8
                        -- Otherwise: full price (no discount)
                        else
                            15
                            + (case when theater.is_3d then 5 else 0 end)
                            + (case when theater.has_fancy_sound then 3 else 0 end)
                            + (case when movie.major_studio then 3 else 0 end)
                    end, 2
                ) as price_per_ticket
            from screening
            join movie on screening.movie_id = movie.movie_id
            join theater on screening.theater_id = theater.theater_id
            where 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (title != null && !title.isBlank()) {
            sql.append(" AND movie.title ILIKE ? ");
            params.add("%" + title + "%");
            System.out.println("Got title: " +  title);
        }
        if (date != null) {
            sql.append(" AND screening.date = ? ");
            params.add(date);
        }
        if (timeStart != null) {
            sql.append(" AND screening.time >= ? ");
            params.add(timeStart);
        }

        sql.append("""
            group by screening.screening_id, theater.theater_id, movie.movie_id, date, time, is_3d, has_fancy_sound, theater.occupancy, movie.release_date, movie.major_studio, theater.has_fancy_sound
            order by date, time;
            """);
        return jdbcTemplate.query(sql.toString(), (rs, rowNum) ->
                new ScreeningTheaterTicketsDto(
                        rs.getInt("screening_id"),
                        rs.getInt("theater_id"),
                        rs.getInt("movie_id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getTime("time").toLocalTime(),
                        rs.getInt("occupancy"),
                        rs.getBoolean("is_3d"),
                        rs.getBoolean("has_fancy_sound"),
                        rs.getInt("available_seats"),
                        rs.getBigDecimal("price_per_ticket")
                ), params.toArray());
    }

    public List<ScreeningTheaterTicketsDto> searchScreeningsByMovieId(int movie_id){
         String query = """
            select
                screening.screening_id,
                theater.theater_id,
                movie.movie_id,
                date,
                time,
                occupancy,
                is_3d,
                has_fancy_sound,
                theater.occupancy -
                    coalesce((select sum(ts.purchase_quantity)
                              from ticket_sale as ts
                                       join ticket as t on ts.ticket_id = t.ticket_id
                              where t.screening_id = screening.screening_id)
                    , 0) as available_seats,
                round(
                    case
                        when movie.release_date < (CURRENT_DATE - INTERVAL '24 months') then
                            (15
                             + (case when theater.is_3d then 5 else 0 end)
                             + (case when theater.has_fancy_sound then 3 else 0 end)
                             + (case when movie.major_studio then 3 else 0 end)
                            ) * 0.6
                        when movie.release_date < (CURRENT_DATE - INTERVAL '2 months') then
                            (15
                             + (case when theater.is_3d then 5 else 0 end)
                             + (case when theater.has_fancy_sound then 3 else 0 end)
                             + (case when movie.major_studio then 3 else 0 end)
                            ) * 0.8
                        else
                            15
                            + (case when theater.is_3d then 5 else 0 end)
                            + (case when theater.has_fancy_sound then 3 else 0 end)
                            + (case when movie.major_studio then 3 else 0 end)
                    end, 2
                ) as price_per_ticket
            from screening
            join movie on screening.movie_id = movie.movie_id
            join theater on screening.theater_id = theater.theater_id
            where movie.movie_id = ?
            group by screening.screening_id, theater.theater_id, movie.movie_id, date, time, is_3d, has_fancy_sound, theater.occupancy, movie.release_date, movie.major_studio, theater.has_fancy_sound
            order by date, time;
            """;
        return jdbcTemplate.query(query, (rs, rowNum) ->
                new ScreeningTheaterTicketsDto(
                        rs.getInt("screening_id"),
                        rs.getInt("theater_id"),
                        rs.getInt("movie_id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getTime("time").toLocalTime(),
                        rs.getInt("occupancy"),
                        rs.getBoolean("is_3d"),
                        rs.getBoolean("has_fancy_sound"),
                        rs.getInt("available_seats"),
                        rs.getBigDecimal("price_per_ticket")
                ), movie_id);
    }
}
