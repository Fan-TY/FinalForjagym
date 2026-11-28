package com.sp.forjagym.service.administrador;

import com.sp.forjagym.dto.historial.ClienteHistorialDto;
import com.sp.forjagym.dto.historial.PagoHistorialDto;

import java.util.List;
import java.util.Map;

public interface HistorialService {
    List<ClienteHistorialDto> clientes(Long idPlan, String estado, String dni);
    List<PagoHistorialDto> pagos(Long idPlan, String dni);
    PagoHistorialDto boleta(Long idDetalle);
    Map<String, Long> activosPorPlan();
}