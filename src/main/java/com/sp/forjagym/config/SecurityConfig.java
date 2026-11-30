package com.sp.forjagym.config;

import com.sp.forjagym.model.seguridad.CustomUserDetails;
import com.sp.forjagym.service.administrador.AdministradorService;
import com.sp.forjagym.service.seguridad.AdminUserDetailsService;
import com.sp.forjagym.service.seguridad.ClienteUserDetailsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ClienteUserDetailsService clienteUserDetailsService;
    private final AdminUserDetailsService adminUserDetailsService;
    private final AdministradorService administradorService;

    public SecurityConfig(ClienteUserDetailsService clienteUserDetailsService,
                          AdminUserDetailsService adminUserDetailsService,
                          AdministradorService administradorService) {
        this.clienteUserDetailsService = clienteUserDetailsService;
        this.adminUserDetailsService = adminUserDetailsService;
        this.administradorService = administradorService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain adminChain(HttpSecurity http) throws Exception {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(adminUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        http
                .securityMatcher("/admin/**")
                .authenticationProvider(provider)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/login").permitAll()
                        .anyRequest().hasRole("ADMIN")
                )
                .addFilterBefore(new TurnoAdminFilter(administradorService), AuthorizationFilter.class)
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .usernameParameter("correo")
                        .passwordParameter("password")
                        .successHandler(exito("idAdmin", "/admin/dashboard"))
                        .failureUrl("/admin/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/admin/logout"))
                        .logoutSuccessUrl("/admin/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain clienteChain(HttpSecurity http) throws Exception {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(clienteUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        http
                .securityMatcher("/cliente/**")
                .authenticationProvider(provider)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/cliente/login",
                                "/cliente/registro/**",
                                "/cliente/inicio",
                                "/cliente/contacto",
                                "/cliente/planes/**",
                                "/cliente/compra/resumen"
                        ).permitAll()
                        .anyRequest().hasRole("CLIENTE")
                )
                .formLogin(form -> form
                        .loginPage("/cliente/login")
                        .loginProcessingUrl("/cliente/login")
                        .usernameParameter("correo")
                        .passwordParameter("password")
                        .successHandler(exito("idCliente", "/cliente/inicio"))
                        .failureUrl("/cliente/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/cliente/logout"))
                        .logoutSuccessUrl("/cliente/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain publicaChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }

    private AuthenticationSuccessHandler exito(String atributoSesion, String destinoPorDefecto) {
        SavedRequestAwareAuthenticationSuccessHandler handler = new SavedRequestAwareAuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                Authentication authentication) throws IOException, ServletException {
                CustomUserDetails usuario = (CustomUserDetails) authentication.getPrincipal();
                request.getSession().setAttribute(atributoSesion, usuario.getId());
                super.onAuthenticationSuccess(request, response, authentication);
            }
        };
        handler.setDefaultTargetUrl(destinoPorDefecto);
        return handler;
    }
}