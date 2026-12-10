
package com.gorrashop.gorra_shop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

            // PERMISOS DE ACCESO

            .authorizeHttpRequests(auth -> auth

                // Recursos estaticos

                .requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()

                // Paginas publicas

                .requestMatchers(
                    "/",
                    "/catalog",
                    "/catalog/**",
                    "/cart",
                    "/cart/**",
                    "/error"
                ).permitAll()

                // Autenticacion

                .requestMatchers(
                    "/login",
                    "/register"
                ).anonymous()

                // Administracion y API REST

                .requestMatchers(
                    "/admin",
                    "/admin/**",
                    "/api/**"
                ).hasRole("ADMIN")

                // Funciones exclusivas del cliente

                .requestMatchers(
                    "/checkout",
                    "/checkout/**",
                    "/my-orders",
                    "/my-orders/**"
                ).hasRole("USER")

                // Cuenta personal

                .requestMatchers(
                    "/account",
                    "/account/**"
                ).hasAnyRole("USER", "ADMIN")

                // Denegar rutas no configuradas

                .anyRequest().denyAll()
            )

            // INICIO DE SESION

            .formLogin(form -> form

                .loginPage("/login")
                .loginProcessingUrl("/login")

                .usernameParameter("email")
                .passwordParameter("password")

                .defaultSuccessUrl("/", false)
                .failureUrl("/login?error")
            )

            // CIERRE DE SESION

            .logout(logout -> logout

                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // PROTECCION DE SESIONES

            .sessionManagement(session -> session

                .sessionFixation(fixation ->
                    fixation.changeSessionId()
                )
            );

        return http.build();
    }
}
