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
    private Integer theaterId;
    private int occupancy;
    @JsonProperty("is3d")
    private boolean is3d;
    private boolean hasFancySound;
}
