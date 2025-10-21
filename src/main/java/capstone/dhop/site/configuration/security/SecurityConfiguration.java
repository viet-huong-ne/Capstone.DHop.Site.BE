package capstone.dhop.site.configuration.security;

import capstone.dhop.site.constant.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Security configuration class that sets up password encoding and method security.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
class SecurityConfiguration {

    private final SecurityProperties securityProperties;
    private final ApplicationJwtDecoder applicationJwtDecoder;
    private final ApplicationJwtEntrypoint applicationJwtEntrypoint;
    private final ApplicationJwtDeniedHandler applicationJwtDeniedHandler;
    private final ApplicationJwtConverter applicationJwtConverter;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()
                        .requestMatchers("/socket.io/**")
                        .permitAll()
                        .requestMatchers(securityProperties.getPublicEndpoints())
                        .permitAll()

                        //                        // Role-based authorization (Example)
                        //                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        //                        .requestMatchers(HttpMethod.GET, "/api/users/**").hasAnyRole("ADMIN",
                        // "USER")
                        //                        .requestMatchers(HttpMethod.POST, "/api/users/**").hasRole("ADMIN")
                        //
                        //                        // Permission-based authorization (Example)
                        //
                        // .requestMatchers("/api/bookings/create").hasAuthority("CREATE_BOOKING")
                        //                        .requestMatchers("/api/payments/**").hasAuthority("MANAGE_PAYMENT")

                        // All other requests need authentication
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(applicationJwtDecoder)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(applicationJwtEntrypoint))
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler(applicationJwtDeniedHandler)
                        .authenticationEntryPoint(applicationJwtEntrypoint));

        return http.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(applicationJwtConverter);
        return converter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(securityProperties.getAllowedOrigins()));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
