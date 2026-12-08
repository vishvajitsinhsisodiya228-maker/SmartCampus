
package com.smartcampus.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // Password Encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Security Filter Chain
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            // CSRF
            .csrf(csrf -> csrf.disable())

            // Authorization
            .authorizeHttpRequests(auth -> auth

                // Public pages
                .requestMatchers(
                    "/",
                    "/login",
                    "/signup",
                    "/register",
                    "/forgot-password",
                    "/reset-password",
                    "/verify",
                    "/feedback",
                    "/reviews",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                // Admin pages
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // Student pages
                .requestMatchers("/student/**")
                .hasRole("STUDENT")

                // Staff pages
                .requestMatchers("/staff/**")
                .hasRole("STAFF")

                // Technician pages
                .requestMatchers("/technician/**")
                .hasRole("TECHNICIAN")

                // General dashboard
                .requestMatchers("/dashboard")
                .authenticated()

                // All remaining pages require login
                .anyRequest().authenticated()
            )

            // Login
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")

                // Role-based dashboard redirect
                .successHandler((request, response, authentication) -> {

                    String redirectUrl;

                    boolean isAdmin = authentication.getAuthorities()
                        .stream()
                        .anyMatch(a ->
                            a.getAuthority().equals("ROLE_ADMIN"));

                    boolean isStudent = authentication.getAuthorities()
                        .stream()
                        .anyMatch(a ->
                            a.getAuthority().equals("ROLE_STUDENT"));

                    boolean isStaff = authentication.getAuthorities()
                        .stream()
                        .anyMatch(a ->
                            a.getAuthority().equals("ROLE_STAFF"));

                    boolean isTechnician = authentication.getAuthorities()
                        .stream()
                        .anyMatch(a ->
                            a.getAuthority().equals("ROLE_TECHNICIAN"));

                    if (isAdmin) {
                        redirectUrl = "/admin/dashboard";
                    } else if (isStudent) {
                        redirectUrl = "/student/dashboard";
                    } else if (isStaff) {
                        redirectUrl = "/staff/dashboard";
                    } else if (isTechnician) {
                        redirectUrl = "/technician/dashboard";
                    } else {
                        redirectUrl = "/login?error=true";
                    }

                    response.sendRedirect(
                        request.getContextPath() + redirectUrl
                    );
                })

                .failureUrl("/login?error=true")
                .permitAll()
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }
}
