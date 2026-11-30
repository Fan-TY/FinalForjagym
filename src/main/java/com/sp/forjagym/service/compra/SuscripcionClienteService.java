package com.sp.forjagym.service.compra;

import com.sp.forjagym.model.compra.DetalleCompra;

import java.util.List;

public interface SuscripcionClienteService {

    DetalleCompra activarDesdeCompra(Long idCliente, Long idSuscripcion, Long idCompra);
    DetalleCompra buscarPorId(Long id);
    List<DetalleCompra> listarPorCliente(Long idCliente);
    List<DetalleCompra> listarActivasPorCliente(Long idCliente);
    boolean tieneActiva(Long idCliente);
    DetalleCompra cancelar(Long id);
    DetalleCompra buscarPorCompra(Long idCompra);
    void validarCategoriaDisponible(Long idCliente, Long idPlan);
}