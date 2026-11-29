package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.DatosDePrueba;
import com.sp.forjagym.model.planes.Categoria;
import com.sp.forjagym.model.planes.Plan;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/cliente/planes")
public class PlanClienteController {

    @GetMapping
    public String planes(Model model) {
        Map<Categoria, List<Plan>> planesPorCategoria = DatosDePrueba.planes().stream()
                .filter(plan -> plan.getCategoria() != null)
                .sorted(Comparator.comparing((Plan plan) -> plan.getCategoria().getNombre())
                        .thenComparing(Plan::getPrecio))
                .collect(Collectors.groupingBy(Plan::getCategoria, LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("planesPorCategoria", planesPorCategoria);
        return "cliente/planes";
    }
}