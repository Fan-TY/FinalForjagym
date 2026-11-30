package com.sp.forjagym.service.seguridad;

import com.sp.forjagym.Repository.cliente.ClienteRepository;
import com.sp.forjagym.model.seguridad.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ClienteUserDetailsService implements UserDetailsService {

    private final ClienteRepository clienteRepository;

    public ClienteUserDetailsService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        return clienteRepository.findByCorreo(correo.trim().toLowerCase())
                .map(c -> new CustomUserDetails(c.getId(), c.getCorreo(), c.getPassword(), "CLIENTE"))
                .orElseThrow(() -> new UsernameNotFoundException("Cliente no encontrado"));
    }
}