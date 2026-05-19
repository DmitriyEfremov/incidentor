package efrd.proj.incidentor.security;

import efrd.proj.incidentor.User.userLog.UserLogRepository;
import efrd.proj.incidentor.services.UserLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final AppUserDetailsService userDetailsService;
    private final DataSource dataSource;
    private final UserLogService userLogService;

    public SecurityConfig(
            AppUserDetailsService userDetailsService,
            DataSource dataSource,
            UserLogService service) {
        this.userDetailsService = userDetailsService;
        this.dataSource = dataSource;
        this.userLogService = service;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors ->cors.configurationSource(corsConfigurationSource()))
                .csrf(csfr -> csfr.disable())
                .authorizeHttpRequests(auth->auth
//                    .requestMatchers("/admin/**").hasRole("ADMIN")
//                    .requestMatchers("/api/user/**").hasAnyRole("ADMIN", "AUDITOR", "EXECUTOR")
//                    .requestMatchers("/api/incident/**").hasAnyRole("ADMIN", "AUDITOR")
//                    .anyRequest().authenticated()
                        .anyRequest().permitAll()
                )
                .formLogin(f-> f
                        .loginProcessingUrl("/login-in-action")
                        .successHandler(getSuccessHandler())
                        .failureHandler(getFailureHandler())
                        .permitAll()
                )
                .logout(auth->auth
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .addLogoutHandler(getLoggerHandler())
                        .clearAuthentication(true)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID","remember-me")
                )
                .authenticationProvider(getProvider())
                .sessionManagement(session ->session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionFixation().migrateSession()
                        .maximumSessions(1)
                        .maxSessionsPreventsLogin(false)
                        .expiredUrl("/login?expired=true")
            );
        return http.build();
    }

    @Bean
    public LogoutHandler getLoggerHandler(){
        return (request, response, authentication) -> {
            userDetailsService.logLogout(authentication);
        };
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setExposedHeaders(List.of("Location"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public DaoAuthenticationProvider getProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(new BCryptPasswordEncoder(12));
        return provider;
    }

    @Bean
    public AuthenticationSuccessHandler getSuccessHandler(){
        return (request, response, authentication) -> {
            userDetailsService.updateLastLoginAndLog(authentication);
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json");

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            log.info("userDetails: {}", userDetails);

            // Формируем JSON ответ
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("redirectUrl", "/incident");  // ← относительный URL
            responseData.put("user", Map.of(
                    "username", userDetails.getUsername(),
                    "roles", userDetails.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toList())
            ));

            userLogService.logLogin(authentication, userDetailsService.findUserByUsername(userDetails.getUsername()));
            response.getWriter().write(new ObjectMapper().writeValueAsString(responseData));
        };
    }


    @Bean
    public AuthenticationFailureHandler getFailureHandler(){
        return (request, response, exception) -> {
            userDetailsService.failedLogin(request.getParameter("username"));
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"error\":\"Invalid credentials\"}");
        };
    }
}
