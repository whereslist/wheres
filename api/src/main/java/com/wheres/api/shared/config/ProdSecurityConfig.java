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
import org.springframework.security.web.authentication.logout.HeaderWriterLogoutHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.header.writers.ClearSiteDataHeaderWriter;
import org.springframework.session.security.SpringSessionBackedSessionRegistry;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true, securedEnabled = true)
@Profile("prod")
public class ProdSecurityConfig {

    @Value("${file.upload.path}")
    private String path;

    @Bean
    public SecurityFilterChain prodSecurityFilterChain(
            HttpSecurity http,
            CustomUserDetailsPort userDetailsService,
            SpringSessionBackedSessionRegistry<?> sessionRegistry) throws Exception {

        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);
        HeaderWriterLogoutHandler clearSiteData = new HeaderWriterLogoutHandler(
                new ClearSiteDataHeaderWriter(ClearSiteDataHeaderWriter.Directive.ALL)
        );

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(requestHandler)
                )
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                        .httpStrictTransportSecurity(Customizer.withDefaults())
                        .contentSecurityPolicy(csp -> csp.policyDirectives("script-src 'self'"))
                        .xssProtection(Customizer.withDefaults())
                )
                .authorizeHttpRequests(authorize -> authorize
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
                        .addLogoutHandler(clearSiteData)
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessUrl("/api/public/login?logout")
                        .deleteCookies("SESSION", "XSRF-TOKEN")
                        .invalidateHttpSession(true)
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK))
                );

        return http.build();
    }
}