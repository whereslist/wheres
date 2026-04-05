package com.wheres.api.shared.config;

import com.wheres.api.account.application.port.CustomUserDetailsPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.session.security.SpringSessionBackedSessionRegistry;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true, securedEnabled = true)
@Profile({"dev", "test"})
public class DevSecurityConfig {

    @Value("${file.upload.path}")
    private String path;

    private static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-resources/**"
    };

    private static final String[] H2_CONSOLE_WHITELIST = {
            "/h2-console/**"
    };

    @Bean
    public SecurityFilterChain devSecurityFilterChain(
            HttpSecurity http,
            CustomUserDetailsPort userDetailsService,
            SpringSessionBackedSessionRegistry<?> sessionRegistry) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(H2_CONSOLE_WHITELIST).permitAll()
                        .requestMatchers(SWAGGER_WHITELIST).permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers(path + "**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/protected/places/**").hasAnyRole("PLACE_OWNER", "PLACE_MANAGER")
                        .requestMatchers("/api/protected/events/**").hasAnyRole("EVENT_ORGANIZER", "EVENT_MANAGER")
                        .requestMatchers("/api/protected/products/**").hasAnyRole("PRODUCT_OWNER", "PRODUCT_MANAGER")
                        .requestMatchers("/api/protected/services/**").hasAnyRole("SERVICE_ORGANIZER", "SERVICE_MANAGER")
                        .requestMatchers("/api/private/places/**").hasRole("PLACE_OWNER")
                        .requestMatchers("/api/private/events/**").hasRole("EVENT_ORGANIZER")
                        .requestMatchers("/api/private/products/**").hasRole("PRODUCT_OWNER")
                        .requestMatchers("/api/private/services/**").hasRole("SERVICE_ORGANIZER")
                        .requestMatchers("/api/auth/**").authenticated()
                        .anyRequest().authenticated()
                )
                .userDetailsService(userDetailsService)
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession()
                        .invalidSessionUrl("/api/public/login?invalid")
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .maximumSessions(5)
                        .maxSessionsPreventsLogin(true)
                        .sessionRegistry(sessionRegistry)
                )
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessUrl("/api/public/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("SESSION")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK))
                );

        return http.build();
    }
}
