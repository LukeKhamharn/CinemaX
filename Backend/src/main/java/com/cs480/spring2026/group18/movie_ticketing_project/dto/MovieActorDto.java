package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MovieActorDto extends MovieCastDto {
    private String characterName;

    public MovieActorDto() {
        super();
    }

    public MovieActorDto(int movie_id, int person_id, String personName, String characterName) {
        super(movie_id, person_id, personName);
        this.characterName = characterName;
    }
}
