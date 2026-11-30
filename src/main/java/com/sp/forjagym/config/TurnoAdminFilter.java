package com.sp.forjagym.config;

import com.sp.forjagym.model.seguridad.CustomUserDetails;
import com.sp.forjagym.service.administrador.AdministradorService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

public class TurnoAdminFilter extends OncePerRequestFilter {

    private final AdministradorService administradorService;

    public TurnoAdminFilter(AdministradorService administradorService) {
        this.administradorService = administradorService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null
                && auth.isAuthenticated()
                && auth.getPrincipal() instanceof CustomUserDetails usuario
                && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                && !administradorService.estaEnHorario(usuario.getId(), LocalDateTime.now())) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
            response.sendRedirect(request.getContextPath() + "/admin/login?turno");
            return;
        }

        chain.doFilter(request, response);
    }
}