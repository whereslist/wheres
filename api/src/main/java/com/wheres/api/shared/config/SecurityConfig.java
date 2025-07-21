package com.wheres.api.shared.config;

import com.wheres.api.account.infrastructure.persistence.SpringUserDetailsRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HeaderWriterLogoutHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter.Directive;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisIndexedHttpSession;
import org.springframework.session.security.SpringSessionBackedSessionRegistry;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
@EnableRedisIndexedHttpSession
public class SecurityConfig<S extends Session> {

    private static final String[] SWAGGER_WHITELIST = {
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/swagger-resources"
    };
    private static final String[] WHITELIST = {
            "/h2-console/**"
    };

    @Value("${file.upload.path}")
    private String path;

    private final FindByIndexNameSessionRepository<S> sessionRepository;
    private final SpringUserDetailsRepository springUserDetailsRepository;

    public SecurityConfig(FindByIndexNameSessionRepository<S> sessionRepository,
                          SpringUserDetailsRepository springUserDetailsRepository) {
        this.sessionRepository = sessionRepository;
        this.springUserDetailsRepository = springUserDetailsRepository;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {

        HeaderWriterLogoutHandler clearSiteData = new HeaderWriterLogoutHandler(
                new ClearSiteDataHeaderWriter(Directive.ALL));

        httpSecurity.cors(Customizer.withDefaults()).csrf(csrf -> csrf.
                        ignoringRequestMatchers(WHITELIST).disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(WHITELIST).permitAll()
                        .requestMatchers(SWAGGER_WHITELIST).permitAll()
                        .requestMatchers("/api/protected/places/**").hasAnyRole("PLACE_OWNER", "PLACE_MANAGER")
                        .requestMatchers("/api/protected/events/**").hasAnyRole("EVENT_ORGANIZER", "EVENT_MANAGER")
                        .requestMatchers("/api/protected/products/**").hasAnyRole("PRODUCT_OWNER", "PRODUCT_MANAGER")
                        .requestMatchers("/api/protected/services/**").hasAnyRole("SERVICE_ORGANIZER", "SERVICE_MANAGER")
                        .requestMatchers("/api/private/places/**").hasRole("PLACE_OWNER")
                        .requestMatchers("/api/private/events/**").hasRole("EVENT_ORGANIZER")
                        .requestMatchers("/api/private/products/**").hasRole("PRODUCT_OWNER")
                        .requestMatchers("/api/private/services/**").hasRole("SERVICE_ORGANIZER")
                        .requestMatchers("/api/auth/**").hasRole("USER")
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers(path + "**").permitAll()
                        .anyRequest().authenticated())
                .userDetailsService(springUserDetailsRepository)
                .sessionManagement(session -> session
                        .sessionFixation().migrateSession()
                        .invalidSessionUrl("/api/public/authentication/login?invalid")
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED).maximumSessions(5)
                        .maxSessionsPreventsLogin(true)
                        .expiredUrl("/api/public/authentication/login?expired")
                        .sessionRegistry(sessionRegistry()))
                .securityContext((securityContext) -> securityContext
                        .requireExplicitSave(false))
                .logout(logout -> logout
                        .addLogoutHandler(clearSiteData)
                        .deleteCookies("SESSION")
                        .invalidateHttpSession(true)
                        .logoutUrl("/api/auth/authentication/logout")
                        .logoutSuccessUrl("/api/public/authentication/login?logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK)))
                .httpBasic(Customizer.withDefaults())
                .headers(httpSecurityHeadersConfigurer -> httpSecurityHeadersConfigurer.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable));

        return httpSecurity.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(
                Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD", "TRACE", "CONNECT"));
        configuration.setAllowedHeaders(List.of("Accept", "Cookie", "Set-Cookie", "Origin", "Content-Type", "Depth",
                "User-Agent", "If-Modified-Since", "Cache-Control", "Authorization", "X-Req", "X-File-Size",
                "X-Requested-With", "X-File-Name"));
        configuration.setExposedHeaders(List.of("Cookie", "Set-Cookie", "Authorization"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    SpringSessionBackedSessionRegistry<S> sessionRegistry() {
        return new SpringSessionBackedSessionRegistry<>(this.sessionRepository);
    }

    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}