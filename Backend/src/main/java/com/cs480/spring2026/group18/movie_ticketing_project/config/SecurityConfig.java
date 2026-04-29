package com.cs480.spring2026.group18.movie_ticketing_project.config;

import com.cs480.spring2026.group18.movie_ticketing_project.filter.JwtFilter;
import com.cs480.spring2026.group18.movie_ticketing_project.service.AccountUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    private final AccountUserDetailsService accountUserDetailsService;
    private final JwtFilter jwtFilter;

    public SecurityConfig(AccountUserDetailsService accountUserDetailsService, JwtFilter jwtFilter) {
        this.accountUserDetailsService = accountUserDetailsService;
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accountUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/screening/add-screening",
                                "/api/screening/taken-times",
                                "/api/screening/all"
                        ).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/api/screening/search",
                                "/api/screening/by-movie/**",
                                "/api/screening/movie/**",
                                "/api/movies/**",
                                "/api/theaters/**",
                                "/api/movie/**",
                                "/api/theater/**"
                        ).permitAll()
                        .requestMatchers("/api/client/**").hasRole("CLIENT")
                        .requestMatchers("/api/analytics/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/ticket/search").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/ticket-sale/my-tickets").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST, "/api/ticket-sale/book").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST, "/api/ticket-sale/guest-book").permitAll()
                        .requestMatchers("/api/payment/**").hasRole("CLIENT")
                        .anyRequest()
                        .authenticated())
                .authenticationProvider(daoAuthenticationProvider())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration  authenticationConfiguration){
        return authenticationConfiguration.getAuthenticationManager();
    }
}
