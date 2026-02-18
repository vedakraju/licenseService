package com.example.licenseService.security;

import com.example.licenseService.service.JwtService;
import com.example.licenseService.service.UserService;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public UrlBasedCorsConfigurationSource configurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(UserService userService, JwtService jwtService) {
        return new JwtAuthenticationFilter(jwtService, userService);
    }

    @Bean
    public SecurityFilterChain filterChain(@NotNull HttpSecurity http,
                                           UrlBasedCorsConfigurationSource configurationSource,
                                           JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.headers(headers -> headers.defaultsDisabled()
                                       .cacheControl(cache -> {})
                                       .contentTypeOptions(contentType -> {})
                                       .addHeaderWriter((request, response) -> response.setHeader("X-Frame-Options",
                                                                                                  "SAMEORIGIN")))
            .cors(cors -> cors.configurationSource(configurationSource))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.requestMatchers("/actuator/**")
                                               .permitAll()
                                               .requestMatchers(HttpMethod.POST, "/login/loginUser")
                                               .permitAll()
                                               .requestMatchers(HttpMethod.POST, "/login/**")
                                               .authenticated()
                                               .requestMatchers(HttpMethod.POST, "/addContent/**")
                                               .authenticated()
                                               .requestMatchers(HttpMethod.POST, "/content/**")
                                               .authenticated()
                                               .requestMatchers(HttpMethod.GET, "/license/**")
                                               .authenticated()
                                               .requestMatchers(HttpMethod.POST, "/users/createUser")
                                               .permitAll()
                                               .requestMatchers(HttpMethod.POST, "/users/**")
                                               .authenticated()
                                               .requestMatchers("/loginUser/**")
                                               .hasAnyAuthority(ROLE_ADMIN)
                                               .requestMatchers("/addContent/**")
                                               .hasAnyAuthority(ROLE_ADMIN)
                                               .requestMatchers("/isEntitled/**")
                                               .hasAnyAuthority(ROLE_ADMIN)
                                               .anyRequest()
                                               .denyAll())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
