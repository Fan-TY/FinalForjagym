package com.sp.forjagym.dto.dashboard;

import java.util.List;
import java.util.Map;

public record DashboardDatosDto(String actualizado,
                                long totalClientes,
                                long planesActivos,
                                long comprasPagadas,
                                String ingresosTotales,
                                ResumenDashboardDto resumen,
                                Map<String, GraficoLinealDto> graficos,
                                Map<String, Long> activosPorPlan,
                                Map<String, Long> suscripcionesPorEstado,
                                List<VentaRecienteDto> ultimasVentas) {
}