package com.spaisingtech.authservice.config;

import com.spaisingtech.authservice.api.ApiErrorResponseWriter;
import com.spaisingtech.authservice.exception.ErrorCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    private final ApiErrorResponseWriter errorResponseWriter;

    public SecurityConfig(ApiErrorResponseWriter errorResponseWriter) {
        this.errorResponseWriter = errorResponseWriter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(form -> form.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger/auth-ui/**",
                                "/swagger/swagger-ui/**"
                        ).permitAll()
                        .anyRequest().denyAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                errorResponseWriter.write(
                                        request,
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        "Unauthorized",
                                        ErrorCodes.AUTH_UNAUTHORIZED
                                )
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                errorResponseWriter.write(
                                        request,
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        "Access denied",
                                        ErrorCodes.AUTH_FORBIDDEN
                                )
                        )
                );

        log.info(
                "SecurityConfig initialized | publicPaths=[/auth/**, swagger] | defaultPolicy=DENY_ALL"
        );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        log.info("PasswordEncoder initialized | algorithm=BCrypt");
        return new BCryptPasswordEncoder();
    }
}
