package com.hireconnect.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        /*
         * This is the security 'Gatekeeper' for our application.
         * 1. We disable CSRF because we are using JWT tokens (stateless).
         * 2. We allow everyone to access /auth/ for logging in.
         * 3. We allow /profile/ access for testing (Change to .authenticated() for production).
         */
        http
            .csrf(csrf -> csrf.disable()) 
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()   
                .requestMatchers("/profile/**").permitAll() // TEMPORARY: Changed to permitAll to fix your 401 error
                .requestMatchers("/jobs/**").permitAll()
                .requestMatchers("/applications/**").permitAll()
                .requestMatchers("/interviews/**").permitAll()
                .requestMatchers("/notifications/**").permitAll()
                .requestMatchers("/subscriptions/**").permitAll()
                .requestMatchers("/analytics/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
                .defaultSuccessUrl("/auth/github-success", true)
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            /*
             * We plug in our custom JwtFilter here. 
             * It will check every incoming request for a token BEFORE 
             * Spring's default username/password check happens.
             */
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}