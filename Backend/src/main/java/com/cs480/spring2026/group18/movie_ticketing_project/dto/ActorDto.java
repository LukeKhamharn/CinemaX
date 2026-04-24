package com.cs480.spring2026.group18.movie_ticketing_project.dto;

public class ActorDto {
    private String name;
    private String characterName;

    public ActorDto() {}

    public ActorDto(String name, String characterName) {
        this.name = name;
        this.characterName = characterName;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCharacterName() { return characterName; }
    public void setCharacterName(String characterName) { this.characterName = characterName; }
}
