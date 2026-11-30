package com.sp.forjagym.service.seguridad;

import com.sp.forjagym.Repository.admin.AdminRepository;
import com.sp.forjagym.model.seguridad.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    public AdminUserDetailsService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        return adminRepository.findByCorreo(correo.trim().toLowerCase())
                .map(a -> new CustomUserDetails(a.getId(), a.getCorreo(), a.getPassword(), "ADMIN"))
                .orElseThrow(() -> new UsernameNotFoundException("Administrador no encontrado"));
    }
}