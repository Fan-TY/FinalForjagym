package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.SesionClave;
import com.sp.forjagym.dto.compra.PagoDto;
import com.sp.forjagym.model.planes.Plan;
import com.sp.forjagym.service.compra.TarjetaService;
import com.sp.forjagym.service.planes.PlanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/compra")
public class CompraClienteController {

    private final PlanService planService;
    private final TarjetaService tarjetaService;

    public CompraClienteController(
            PlanService planService,
            TarjetaService tarjetaService) {
        this.planService = planService;
        this.tarjetaService = tarjetaService;
    }

    @GetMapping("/resumen")
    public String resumen(HttpSession session, Model model) {

        Long idPlan = (Long) session.getAttribute(
                SesionClave.PLAN_SELECCIONADO
        );

        if (idPlan == null) {
            return "redirect:/cliente/planes";
        }

        Plan plan = planService.buscarPorId(idPlan);

        model.addAttribute("plan", plan);

        return "cliente/compra_resumen";
    }

    @GetMapping("/pago")
    public String pago(HttpSession session, Model model) {

        Long idPlan = (Long) session.getAttribute(
                SesionClave.PLAN_SELECCIONADO
        );

        if (idPlan == null) {
            return "redirect:/cliente/planes";
        }

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        Plan plan = planService.buscarPorId(idPlan);

        model.addAttribute("pago", new PagoDto());
        model.addAttribute("plan", plan);
        model.addAttribute("tarjetas",
                tarjetaService.listarPorCliente(idCliente));

        return "cliente/compra_pago";
    }
}
