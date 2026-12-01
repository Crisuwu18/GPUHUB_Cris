package com.GPUHUB.GPUHUB.configuracion;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@Order(1) // Asegura que esta configuración se aplique antes que la configuración principal
public class SeguridadTrabajadorConfig {

    private final UserDetailsService trabajadorUserDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final ManejadorAutenticacionExitosaTrabajador manejadorAutenticacionExitosaTrabajador;
    private final CorsConfigurationSource corsConfigurationSource;
    private final ControlIntentosLogin controlIntentosLogin;

    public SeguridadTrabajadorConfig(@Qualifier("trabajadorUserDetailsService") UserDetailsService trabajadorUserDetailsService,
                                   PasswordEncoder passwordEncoder,
                                   ManejadorAutenticacionExitosaTrabajador manejadorAutenticacionExitosaTrabajador,
                                   CorsConfigurationSource corsConfigurationSource,
                                   ControlIntentosLogin controlIntentosLogin) {
        this.trabajadorUserDetailsService = trabajadorUserDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.manejadorAutenticacionExitosaTrabajador = manejadorAutenticacionExitosaTrabajador;
        this.corsConfigurationSource = corsConfigurationSource;
        this.controlIntentosLogin = controlIntentosLogin;
    }

    @Bean
    @Order(1) // Asegurar que esta configuración se aplique primero
    public SecurityFilterChain trabajadorFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher(
                "/trabajador/login",
                "/trabajador/login/**",
                "/trabajador/logout",
                "/trabajador/panel/**",
                "/api/trabajador/**",
                "/trabajador/cambios-trabajador"
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/trabajador/login",
                    "/trabajador/login/**"
                ).permitAll()
                .requestMatchers(
                    "/trabajador/panel/**",
                    "/trabajador/logout",
                    "/api/trabajador/**",
                    "/trabajador/cambios-trabajador"
                ).hasRole("TRABAJADOR")
                .anyRequest().denyAll()
            )
            .formLogin(form -> form
                .loginPage("/trabajador/login")
                .loginProcessingUrl("/trabajador/login")
                .successHandler((request, response, authentication) -> {
                    controlIntentosLogin.exitoso(authentication.getName());
                    manejadorAutenticacionExitosaTrabajador.onAuthenticationSuccess(request, response, authentication);
                })
                .failureHandler((request, response, exception) -> {
                    String cuenta = request.getParameter("username");
                    controlIntentosLogin.fallo(cuenta);
                    response.sendRedirect(controlIntentosLogin.bloqueado(cuenta)
                            ? "/trabajador/login?error=bloqueado"
                            : "/trabajador/login?error=true");
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/trabajador/logout")
                .logoutSuccessUrl("/trabajador/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            .csrf(csrf -> { })
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; script-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com https://code.jquery.com; style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com https://fonts.googleapis.com https://code.jquery.com; font-src 'self' https://cdnjs.cloudflare.com https://fonts.gstatic.com; img-src 'self' data: blob:; connect-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'"))
                .frameOptions(frame -> frame.deny())
                .xssProtection(xss -> xss.disable()))
            .authenticationProvider(trabajadorAuthenticationProvider());

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider trabajadorAuthenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(trabajadorUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean(name = "trabajadorAuthenticationManager")
    public AuthenticationManager trabajadorAuthenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    // El bean corsConfigurationSource ahora está definido en la clase CorsConfig
}
