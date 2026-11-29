package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.DatosDePrueba;
import com.sp.forjagym.dto.cliente.PerfilClienteDto;
import com.sp.forjagym.model.cliente.Cliente;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/perfil")
public class PerfilClienteController {

    @GetMapping
    public String perfil(Model model) {
        Cliente cliente = DatosDePrueba.cliente();
        model.addAttribute("perfil", new PerfilClienteDto());
        model.addAttribute("cliente", cliente);
        model.addAttribute("tarjetas", cliente.getTarjetas());
        model.addAttribute("suscripcionActiva", DatosDePrueba.detalle());
        return "cliente/perfil";
    }
}