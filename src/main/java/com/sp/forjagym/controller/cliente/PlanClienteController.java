
package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.service.planes.PlanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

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
}
