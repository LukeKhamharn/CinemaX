package com.cs480.spring2026.group18.movie_ticketing_project.dto;

public record ApiErrorResponse(
        String timestamp,
        int status,
        String error,
        String message,
        String path
) {
}

