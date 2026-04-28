package com.cs480.spring2026.group18.movie_ticketing_project.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "guest")
@Getter
@Setter
public class GuestProperties {
    String email;
}
