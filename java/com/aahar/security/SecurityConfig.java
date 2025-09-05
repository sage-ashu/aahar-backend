package com.aahar.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, CustomUserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for REST APIs
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/customer/login", "/customer/register").permitAll()
                .requestMatchers("/owner/login", "/owner/register").permitAll()
                .requestMatchers("/api/cart/**").hasRole("CUSTOMER")
                .requestMatchers("/api/customerAddress/**").hasRole("CUSTOMER")
                .requestMatchers("/customer/profile","/customer/delete","/customer/updatePassword","/customer/updateProfile").hasRole("CUSTOMER")
                .requestMatchers("/dish/addDish","/dish/editDish","/dish/{dishId}").hasRole("OWNER")
                .requestMatchers("/dish/getRestaurantDishes").permitAll()
                .requestMatchers("/order/placeOrder","/order/customerOrders","/order/rating").hasRole("CUSTOMER")
                .requestMatchers("/order/status/{orderId}", "/order/restaurant").hasRole("OWNER")
                .requestMatchers("/api/owner/restaurant/addRestaurant","/api/owner/restaurant/updateRestaurantById","/api/owner/restaurant/updateAddress","/api/owner/restaurant/getRestaurant","/api/owner/restaurant/deleteRestaurant","/api/owner/restaurant/updateStatus/**").hasRole("OWNER")
                .requestMatchers("/api/owner/restaurant/getRestaurantById/**","/api/owner/restaurant/restaurantInCity").hasRole("CUSTOMER")
                .requestMatchers("/owner/update","/owner/updatePassword","/owner/profile").hasRole("OWNER")
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .userDetailsService(userDetailsService)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Password encoder bean using BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Expose the AuthenticationManager bean for authentication purposes
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
