package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.DatosDePrueba;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/planes")
public class PlanClienteController {

    @GetMapping
    public String planes(Model model) {
        model.addAttribute("planes", DatosDePrueba.planes());
        return "cliente/planes";
    }
}