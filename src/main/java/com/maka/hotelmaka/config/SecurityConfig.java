package com.maka.hotelmaka.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/logout",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico",
                                "/sin-permiso"
                        ).permitAll()

                        .requestMatchers("/dashboard-admin", "/reportes").hasRole("ADMIN")

                        .requestMatchers(
                                "/dashboard",
                                "/reservas",
                                "/nueva-reserva",
                                "/guardar-reserva",
                                "/editar-reserva/**",
                                "/actualizar-reserva",
                                "/eliminar-reserva/**",
                                "/servicios",
                                "/guardar-servicio",
                                "/editar-servicio/**",
                                "/actualizar-servicio",
                                "/eliminar-servicio/**",
                                "/volver-dashboard"
                        ).authenticated()

                        .anyRequest().authenticated()
                )

                .exceptionHandling(error -> error
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.sendRedirect("/?authRequired=true");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.sendRedirect("/sin-permiso");
                        })
                )

                .logout(logout -> logout.disable())

                .build();
    }
}