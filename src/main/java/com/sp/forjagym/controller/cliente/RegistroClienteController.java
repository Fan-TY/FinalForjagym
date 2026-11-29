package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.dto.cliente.RegistroClienteDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/registro")
public class RegistroClienteController {

    @GetMapping
    public String registro(Model model) {
        model.addAttribute("registro", new RegistroClienteDto());
        return "cliente/registro";
    }
}