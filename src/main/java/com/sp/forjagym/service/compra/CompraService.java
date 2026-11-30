package com.sp.forjagym.service.compra;

import com.sp.forjagym.model.compra.Compra;

import java.util.List;

public interface CompraService {
    Compra guardar(Compra compra, Long idTarjeta);
    Compra comprarSuscripcion(Long idCliente, Long idTarjeta, Long idSuscripcion);
    Compra comprarSuscripciones(Long idCliente, Long idTarjeta, List<Long> idPlanes);
    Compra buscarPorId(Long id);
    Compra buscarDeCliente(Long idCliente, Long idCompra);
    List<Compra> listar();
    List<Compra> listarPorCliente(Long idCliente);
    void ocultar(Long idCliente, Long idCompra);
}