package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.DatosDePrueba;
import com.sp.forjagym.dto.compra.PagoDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/compra")
public class CompraClienteController {

    @GetMapping("/resumen")
    public String resumen(Model model) {
        model.addAttribute("plan", DatosDePrueba.plan());
        return "cliente/compra_resumen";
    }

    @GetMapping("/pago")
    public String pago(Model model) {
        model.addAttribute("pago", new PagoDto());
        model.addAttribute("plan", DatosDePrueba.plan());
        model.addAttribute("tarjetas", DatosDePrueba.cliente().getTarjetas());
        return "cliente/compra_pago";
    }

    @GetMapping("/confirmacion")
    public String confirmacion(Model model) {
        model.addAttribute("compra", DatosDePrueba.compra());
        model.addAttribute("nueva", true);
        return "cliente/comprobante";
    }
}