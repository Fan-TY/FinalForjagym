package com.sp.forjagym.service.administrador;

import com.sp.forjagym.dto.dashboard.GraficoLinealDto;
import com.sp.forjagym.dto.dashboard.ResumenDashboardDto;

import java.util.Map;

public interface ContabilidadService {
    ResumenDashboardDto resumen();
    Map<String, GraficoLinealDto> graficos();
}