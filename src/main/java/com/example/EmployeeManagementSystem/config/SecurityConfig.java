package com.example.EmployeeManagementSystem.config;

import com.example.EmployeeManagementSystem.constants.SecurityConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // Disable CSRF for simplicity in API
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-resources/**", "/webjars/**").permitAll()
                .requestMatchers(SecurityConstants.DEPARTMENTS_API).hasRole(SecurityConstants.ADMIN_ROLE)
                .requestMatchers(SecurityConstants.EMPLOYEES_API).hasRole(SecurityConstants.ADMIN_ROLE)
                .requestMatchers(SecurityConstants.EMPLOYEES_DETAIL_API).hasAnyRole(SecurityConstants.ADMIN_ROLE, SecurityConstants.USER_ROLE)
                .requestMatchers(SecurityConstants.LEAVES_API).hasAnyRole(SecurityConstants.ADMIN_ROLE, SecurityConstants.USER_ROLE)
                .requestMatchers(SecurityConstants.LEAVES_DETAIL_API).hasAnyRole(SecurityConstants.ADMIN_ROLE, SecurityConstants.USER_ROLE)
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.withDefaultPasswordEncoder()
            .username(SecurityConstants.ADMIN_USERNAME)
            .password(SecurityConstants.ADMIN_PASSWORD)
            .roles(SecurityConstants.ADMIN_ROLE)
            .build();

        UserDetails user = User.withDefaultPasswordEncoder()
            .username(SecurityConstants.USER_USERNAME)
            .password(SecurityConstants.USER_PASSWORD)
            .roles(SecurityConstants.USER_ROLE)
            .build();

        return new InMemoryUserDetailsManager(admin, user);
    }
}
