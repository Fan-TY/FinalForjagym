package com.sp.forjagym.controller.admin;

import com.sp.forjagym.controller.DatosDePrueba;
import com.sp.forjagym.dto.cliente.RegistroClienteDto;
import com.sp.forjagym.dto.compra.PagoDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/clientes/registrar")
public class RegistroClienteAdminController {

    @GetMapping
    public String datos(Model model) {
        model.addAttribute("registro", new RegistroClienteDto());
        return "admin/registro_datos";
    }

    @GetMapping("/plan")
    public String plan(Model model) {
        model.addAttribute("planes", DatosDePrueba.planes());
        model.addAttribute("seleccionado", 1L);
        return "admin/registro_plan";
    }

    @GetMapping("/pago")
    public String pago(Model model) {
        model.addAttribute("pago", new PagoDto());
        model.addAttribute("plan", DatosDePrueba.plan());
        return "admin/registro_pago";
    }

    @GetMapping("/exito")
    public String exito(Model model) {
        model.addAttribute("cliente", DatosDePrueba.cliente());
        model.addAttribute("compra", DatosDePrueba.compra());
        return "admin/registro_exito";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/admin/clientes/registrar";
    }
}