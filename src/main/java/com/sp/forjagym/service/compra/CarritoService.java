package com.sp.forjagym.service.compra;

import com.sp.forjagym.dto.compra.CarritoResumenDto;

import java.util.List;

public interface CarritoService {

    List<Long> agregar(List<Long> carrito, Long idPlan, Long idCliente);
    List<Long> quitar(List<Long> carrito, Long idPlan);
    CarritoResumenDto resumir(List<Long> carrito);
}