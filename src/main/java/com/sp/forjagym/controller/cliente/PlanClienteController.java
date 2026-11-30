package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.SesionClave;
import com.sp.forjagym.model.planes.EstadoPlan;
import com.sp.forjagym.model.planes.Plan;
import com.sp.forjagym.service.planes.PlanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente/planes")
public class PlanClienteController {

    private final PlanService planService;

    public PlanClienteController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public String planes(Model model) {
        model.addAttribute("planes", planService.listarPlanesActivos());
        return "cliente/planes";
    }

    @PostMapping("/seleccionar")
    public String seleccionar(@RequestParam Long idPlan,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        Plan plan;

        try {
            plan = planService.buscarPorId(idPlan);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/planes";
        }

        if (plan.getEstadoPlan() != EstadoPlan.activo) {
            redirectAttributes.addFlashAttribute("error", "El plan seleccionado no está disponible.");
            return "redirect:/cliente/planes";
        }

        session.setAttribute(SesionClave.PLAN_SELECCIONADO, plan.getId());

        return "redirect:/cliente/compra/resumen";
    }
}