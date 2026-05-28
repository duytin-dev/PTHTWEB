package com.ntt.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntt.filters.InstructorVerifiedFilter;
import com.ntt.filters.JwtFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableTransactionManagement
@ComponentScan(basePackages = {"com.ntt.repository", "com.ntt.service", "com.ntt.filters", "com.ntt.utils"})
public class SpringSecurityConfigs {

    @Autowired
    private JwtFilter jwtFilter;

    @Autowired
    private InstructorVerifiedFilter instructorVerifiedFilter;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher(new AntPathRequestMatcher("/api/**"))
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests((requests) -> requests.requestMatchers(new AntPathRequestMatcher("/api/v1/auth/**"))
                        .permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/courses/**"))
                        .permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/categories/**"))
                        .permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/payments/momo/ipn"))
                        .permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/admin/**"))
                        .hasRole("ADMIN")
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/instructor/**"))
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/student/**"))
                        .hasAnyRole("STUDENT", "ADMIN")
                        .requestMatchers(new AntPathRequestMatcher("/api/v1/chat/**"))
                        .hasAnyRole("STUDENT", "INSTRUCTOR", "ADMIN")
                        .anyRequest()
                        .authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(instructorVerifiedFilter, JwtFilter.class);
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain adminSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher(new OrRequestMatcher(
                        new AntPathRequestMatcher("/admin/**"),
                        new AntPathRequestMatcher("/"),
                        new AntPathRequestMatcher("/login")))
                .csrf(c -> c.disable())
                .authorizeHttpRequests((requests) -> requests.requestMatchers(
                                new AntPathRequestMatcher("/"), 
                                new AntPathRequestMatcher("/admin/**"))
                        .hasRole("ADMIN")
                        .anyRequest()
                        .permitAll())
                .formLogin(form -> form.loginPage("/admin/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/admin/login?error=true")
                        .permitAll())
                .logout((logout) -> logout.logoutSuccessUrl("/admin/login").permitAll());
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of("http://localhost:3000/"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
