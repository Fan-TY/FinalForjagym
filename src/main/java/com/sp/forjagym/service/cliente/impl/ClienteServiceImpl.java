package com.sp.forjagym.service.cliente.impl;

import com.sp.forjagym.Repository.cliente.ClienteRepository;
import com.sp.forjagym.entity.cliente.ClienteEntity;
import com.sp.forjagym.mapper.cliente.ClienteMapper;
import com.sp.forjagym.model.cliente.Cliente;
import com.sp.forjagym.service.cliente.ClienteService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    private static final String TELEFONO = "^\\+?[0-9 ]{9,15}$";
    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;

    public ClienteServiceImpl(ClienteRepository clienteRepository,
                              ClienteMapper clienteMapper,
                              PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Cliente registrar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Los datos del cliente son obligatorios");
        }
        if (vacio(cliente.getNombre())) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        if (vacio(cliente.getApellido())) {
            throw new IllegalArgumentException("El apellido del cliente es obligatorio");
        }
        if (vacio(cliente.getCorreo())) {
            throw new IllegalArgumentException("El correo del cliente es obligatorio");
        }
        if (vacio(cliente.getDni())) {
            throw new IllegalArgumentException("El documento del cliente es obligatorio");
        }
        if (vacio(cliente.getPassword())) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        String correo = normalizarCorreo(cliente.getCorreo());
        if (clienteRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("Ya existe un cliente con ese correo");
        }
        if (clienteRepository.existsByDni(cliente.getDni().trim())) {
            throw new IllegalArgumentException("Ya existe un cliente con ese documento");
        }
        ClienteEntity entity = clienteMapper.toEntity(cliente);
        entity.setId(null);
        entity.setCorreo(correo);
        entity.setDni(cliente.getDni().trim());
        entity.setPassword(passwordEncoder.encode(cliente.getPassword()));
        return clienteMapper.toModel(clienteRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteMapper.toModelList(clienteRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long idCliente) {
        return clienteMapper.toModel(buscarEntidad(idCliente));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeEmail(String correo) {
        return clienteRepository.existsByCorreo(normalizarCorreo(correo));
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente buscarPorEmail(String correo) {
        return clienteRepository.findByCorreo(normalizarCorreo(correo))
                .map(clienteMapper::toModelParaLogin)
                .orElse(null);
    }

    @Override
    @Transactional
    public Cliente actualizarContacto(Long idCliente, String telefono, String contactoEmergencia, String passwordNueva) {
        ClienteEntity cliente = buscarEntidad(idCliente);
        if (telefono == null || !telefono.trim().matches(TELEFONO)) {
            throw new IllegalArgumentException("El teléfono no es válido");
        }
        if (contactoEmergencia == null || !contactoEmergencia.trim().matches(TELEFONO)) {
            throw new IllegalArgumentException("El contacto de emergencia no es válido");
        }
        cliente.setTelefono(telefono.trim());
        cliente.setContactoEmergencia(contactoEmergencia.trim());
        if (passwordNueva != null && !passwordNueva.isBlank()) {
            if (passwordNueva.length() < LONGITUD_MINIMA_PASSWORD) {
                throw new IllegalArgumentException(
                        "La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres");
            }
            cliente.setPassword(passwordEncoder.encode(passwordNueva));
        }
        return clienteMapper.toModel(clienteRepository.save(cliente));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeNumDocumento(String dni) {
        return dni != null && clienteRepository.existsByDni(dni.trim());
    }

    private ClienteEntity buscarEntidad(Long idCliente) {
        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("El cliente no existe"));
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }
}