package com.excelr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService users(Accounts accounts) {
        return email -> {
            Account a = accounts.findById(email).orElseThrow(() -> new UsernameNotFoundException(email));
            return User.withUsername(email).password(a.hash).roles("MANAGER").build();
        };
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a
            .requestMatchers("/", "/index.html", "/app.js", "/style.css", "/csrf", "/register", "/error").permitAll()
            .anyRequest().authenticated())
            .exceptionHandling(e -> e.authenticationEntryPoint((r,s,x) -> s.setStatus(401)))
            .formLogin(f -> f.loginProcessingUrl("/login")
                .successHandler((r,s,a) -> s.setStatus(204))
                .failureHandler((r,s,x) -> s.setStatus(401)).permitAll())
            .logout(l -> l.logoutSuccessHandler((r,s,a) -> s.setStatus(204))).build();
    }
}
