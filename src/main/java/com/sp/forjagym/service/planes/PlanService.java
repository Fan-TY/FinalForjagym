package com.sp.forjagym.service.planes;

import com.sp.forjagym.dto.planes.PlanDto;
import com.sp.forjagym.model.planes.Plan;

import java.util.List;

public interface PlanService {
    Plan crear(PlanDto dto, Long idCategoria, Long idAdmin);
    Plan actualizar(Long id, PlanDto dto, Long idCategoria);
    Plan buscarPorId(Long id);
    PlanDto buscarDtoPorId(Long id);
    List<Plan> listarTodos();
    List<Plan> listarPlanesActivos();
}