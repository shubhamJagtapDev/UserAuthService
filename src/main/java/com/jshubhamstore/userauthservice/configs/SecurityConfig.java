package com.jshubhamstore.userauthservice.configs;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;

@Configuration
public class SecurityConfig {
    @Bean
    public BCryptPasswordEncoder getBCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey hs256macAlgorithmSecretKeyForCurrentAppSession() {
        // TODO Generate this secret key externally and pass using a vault or AWS Secret Manager
        // Why? If the application gets restarted a new key will be generated and all the previously created tokens will
        // get invalided
        MacAlgorithm hs256macAlgorithm = Jwts.SIG.HS256;
        return hs256macAlgorithm.key().build();
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // For initial testing permitting all the requests
        // TODO Will add fine grain access control as the service grows and we hit production deployment
        http.authorizeHttpRequests(authorize ->
                        authorize.anyRequest().permitAll())
                .cors(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }
}
