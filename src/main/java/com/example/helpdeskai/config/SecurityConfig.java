package com.example.helpdeskai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
  @Bean
  InMemoryUserDetailsManager userDetailsService() {
    UserDetails alice = User.withUsername("alice").password("{noop}password").roles("USER").build();
    UserDetails opIt = User.withUsername("op_it").password("{noop}password").roles("OP_IT").build();
    UserDetails opHr = User.withUsername("op_hr").password("{noop}password").roles("OP_HR").build();
    UserDetails opFin = User.withUsername("op_fin").password("{noop}password").roles("OP_FIN").build();
    UserDetails opFac = User.withUsername("op_fac").password("{noop}password").roles("OP_FAC").build();
    return new InMemoryUserDetailsManager(alice, opIt, opHr, opFin, opFac);
  }

  @Bean
  SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/auth/**", "/css/**", "/js/**", "/webjars/**").permitAll()
            .anyRequest().authenticated())
        .formLogin(login -> login
            .loginPage("/auth/login").permitAll())
        .logout(logout -> logout.logoutSuccessUrl("/auth/login?logout"))
        .build();
  }
}
