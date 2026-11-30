package com.sp.forjagym.service.compra;

import com.sp.forjagym.model.compra.Compra;

import java.util.List;

public interface CompraClienteService {
    Compra comprarPlan(Long idCliente, Long idSuscripcion, Long idTarjeta);
    Compra comprarPlanes(Long idCliente, List<Long> idPlanes, Long idTarjeta);
}