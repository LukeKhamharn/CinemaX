package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TheaterDto {
    private Integer theater_id;
    private int occupancy;
    @JsonProperty("is_3d")
    private boolean is_3d;
    private boolean has_fancy_sound;
}
