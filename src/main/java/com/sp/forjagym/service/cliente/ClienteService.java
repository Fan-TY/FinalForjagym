package com.sp.forjagym.service.cliente;

import com.sp.forjagym.model.cliente.Cliente;

import java.util.List;

public interface ClienteService {
    Cliente registrar(Cliente cliente);
    List<Cliente> listarTodos();
    Cliente buscarPorId(Long idCliente);
    boolean existeEmail(String email);
    Cliente buscarPorEmail(String email);
    Cliente actualizarContacto(Long idCliente, String telefono, String contactoEmergencia, String passwordNueva);
    boolean existeNumDocumento(String numDocumento);
}