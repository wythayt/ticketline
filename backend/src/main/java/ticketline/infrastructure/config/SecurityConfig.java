package ticketline.infrastructure.config;

import org.springframework.http.HttpMethod;
import ticketline.infrastructure.security.JwtAuthorizationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true, prePostEnabled = true)
@Configuration
public class SecurityConfig {

    private final JwtAuthorizationFilter jwtAuthorizationFilter;

    @Autowired
    public SecurityConfig(JwtAuthorizationFilter jwtAuthorizationFilter) {
        this.jwtAuthorizationFilter = jwtAuthorizationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(headers -> headers
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(
                    "/api/login",
                    "/api/logout",
                    "/api/register",
                    "/api/register/**"
                ).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/register").permitAll()


                .requestMatchers(
                    "/api/events",
                    "/api/events/**",
                    "/api/performances/",
                    "/api/events/performances/**"
                ).permitAll()

                .requestMatchers("/api/seatmap", "/api/seatmap/**").permitAll()


                .requestMatchers(HttpMethod.GET, "/api/news", "/api/news/public/**").permitAll()


                .requestMatchers("/media/**").permitAll()
                .requestMatchers("/api/journal", "/api/journal/**").permitAll()
                .requestMatchers("/api/invoices", "/api/invoices/**").permitAll()
                .requestMatchers("/api/checkout/**").authenticated()
                .requestMatchers("/api/cart", "/api/cart/**").permitAll()
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .requestMatchers("/health", "/health/**").permitAll()
                .requestMatchers("/", "/index.html", "/favicon.ico").permitAll()
                .requestMatchers("/assets/**").permitAll()
                .requestMatchers("/*.js", "/*.css", "/*.map").permitAll()
                .requestMatchers("/api/search/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/search/performances/by-event-ids").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/search/performances").permitAll()
                .requestMatchers("/api/admin/**").hasAuthority("ADMIN")
                .requestMatchers("/api/account/**").hasAuthority("CUSTOMER")
                .requestMatchers("/api/unlock-requests").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/forgot-password").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/reset-password").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/reset-password/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/reset-password/remaining").permitAll()

                .requestMatchers("/scan", "/scan/**").permitAll()

                .requestMatchers("/api/merch/**").permitAll()
                .requestMatchers("/api/my-points/**").permitAll()

                .requestMatchers(HttpMethod.POST, "/api/cart/addMerch").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Configuration
    public static class CorsConfig implements WebMvcConfigurer {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/**")
                .allowedOriginPatterns(
                    "http://localhost:4200",
                    "https://*.apps.student.inso-w.at",
                    "http://*.nip.io:*",
                    "http://ticketline4tickets.35.246.175.1.nip.io:31994"
                )
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization", "Location")
                .allowCredentials(true);
        }
    }
}
