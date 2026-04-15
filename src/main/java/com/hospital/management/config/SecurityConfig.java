package com.hospital.management.config;

import com.hospital.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth =
            new DaoAuthenticationProvider();
        auth.setUserDetailsService(userService);
        auth.setPasswordEncoder(passwordEncoder);
        return auth;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
            		.requestMatchers(
            			    "/",
            			    "/role-select",
            			    "/login",
            			    "/login**",
            			    "/dashboard",
            			    "/patient/register",
            			    "/css/**",
            			    "/js/**",
            			    "/images/**",
            			    "/generate-hash",
            			    "/favicon.ico"
            			).permitAll()
                .requestMatchers("/admin/**")
                    .hasAuthority("ROLE_ADMIN")
                .requestMatchers("/doctor/**")
                    .hasAuthority("ROLE_DOCTOR")
                .requestMatchers("/patient/**")
                    .hasAuthority("ROLE_PATIENT")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
            	    .loginPage("/login")
            	    .loginProcessingUrl("/login")
            	    .defaultSuccessUrl("/dashboard", true)
            	    .failureHandler((request, response, exception) -> {
            	        String role = request.getParameter("role");
            	        String redirectUrl = "/login?error=true";
            	        if (role != null && !role.isEmpty()) {
            	            redirectUrl += "&role=" + role;
            	        }
            	        response.sendRedirect(redirectUrl);
            	    })
            	    .permitAll()
            	)
            .logout(logout -> logout
                .logoutRequestMatcher(
                    new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );
        return http.build();
    }
}