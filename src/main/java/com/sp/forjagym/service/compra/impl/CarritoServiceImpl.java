package com.sp.forjagym.service.compra.impl;

import com.sp.forjagym.dto.compra.CarritoResumenDto;
import com.sp.forjagym.model.planes.Categoria;
import com.sp.forjagym.model.planes.EstadoPlan;
import com.sp.forjagym.model.planes.Plan;
import com.sp.forjagym.service.compra.CarritoService;
import com.sp.forjagym.service.compra.SuscripcionClienteService;
import com.sp.forjagym.service.planes.PlanService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CarritoServiceImpl implements CarritoService {

    private final PlanService planService;
    private final SuscripcionClienteService suscripcionClienteService;

    public CarritoServiceImpl(PlanService planService,
                              SuscripcionClienteService suscripcionClienteService) {
        this.planService = planService;
        this.suscripcionClienteService = suscripcionClienteService;
    }

    @Override
    public List<Long> agregar(List<Long> carrito, Long idPlan, Long idCliente) {
        Plan plan = planService.buscarPorId(idPlan);

        if (plan.getEstadoPlan() != EstadoPlan.activo) {
            throw new IllegalStateException("El plan seleccionado no está disponible.");
        }

        if (carrito.contains(idPlan)) {
            throw new IllegalStateException("Este plan ya está en tu carrito.");
        }

        Long idCategoria = categoriaDe(plan);

        if (idCategoria != null) {
            for (Plan existente : planesDe(carrito)) {
                if (idCategoria.equals(categoriaDe(existente))) {
                    throw new IllegalStateException(
                            "Ya tienes en el carrito un plan de la categoría "
                                    + plan.getCategoria().getNombre()
                                    + ". Solo puedes agregar planes de categorías diferentes.");
                }
            }
        }

        if (idCliente != null) {
            suscripcionClienteService.validarCategoriaDisponible(idCliente, idPlan);
        }

        List<Long> actualizado = new ArrayList<>(carrito);
        actualizado.add(idPlan);
        return actualizado;
    }

    @Override
    public List<Long> quitar(List<Long> carrito, Long idPlan) {
        List<Long> actualizado = new ArrayList<>(carrito);
        actualizado.remove(idPlan);
        return actualizado;
    }

    @Override
    public CarritoResumenDto resumir(List<Long> carrito) {
        List<Plan> planes = planesDe(carrito);
        BigDecimal total = BigDecimal.ZERO;
        for (Plan plan : planes) {
            total = total.add(plan.getPrecio());
        }
        return new CarritoResumenDto(planes, total);
    }

    private List<Plan> planesDe(List<Long> carrito) {
        List<Plan> planes = new ArrayList<>();
        for (Long id : carrito) {
            try {
                planes.add(planService.buscarPorId(id));
            } catch (IllegalArgumentException e) {
                continue;
            }
        }
        return planes;
    }

    private Long categoriaDe(Plan plan) {
        Categoria categoria = plan.getCategoria();
        return categoria == null ? null : categoria.getId();
    }
}