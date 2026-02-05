package com.mwd.cementerio.security;

import com.mwd.cementerio.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/assets/**").permitAll()

                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/ayuntamientos/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/parcelas/**").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/difuntos/**").permitAll()

                        .requestMatchers("/api/ayuntamientos/**").permitAll()
                        .requestMatchers("/api/facturas/**").permitAll()
                        .requestMatchers("/api/servicios/**").permitAll()
                        .requestMatchers("/api/servicios-realizados/**").permitAll()
                        .requestMatchers("/api/tarifas/**").permitAll()
                        .requestMatchers("/api/cementerios/**").permitAll()
                        .requestMatchers("/api/zonas/**").permitAll()
                        .requestMatchers("/api/clientes/**").permitAll()
                        .requestMatchers("/api/concesiones/**").permitAll()
                        .requestMatchers("/api/difuntos/**").permitAll()
                        .requestMatchers("/api/localidades/**").permitAll()
                        .requestMatchers("/api/provincias/**").permitAll()
                        .requestMatchers("/api/parcelas/**").permitAll()
                        .requestMatchers("/api/contratacion/**").permitAll()
                        .requestMatchers("/api/pagos/**").permitAll()
                        .requestMatchers("/mock-redsys/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/pagos/callback").permitAll()

                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200")); // Tu Angular
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Cache-Control"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
