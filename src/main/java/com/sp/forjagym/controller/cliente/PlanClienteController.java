package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.CarritoSesion;
import com.sp.forjagym.service.compra.CarritoService;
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
    private final CarritoService carritoService;

    public PlanClienteController(PlanService planService,
                                 CarritoService carritoService) {
        this.planService = planService;
        this.carritoService = carritoService;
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
        Long idCliente = (Long) session.getAttribute("idCliente");

        try {
            CarritoSesion.guardar(session,
                    carritoService.agregar(CarritoSesion.obtener(session), idPlan, idCliente));
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/planes";
        }

        redirectAttributes.addFlashAttribute("exito", "El plan se agregó a tu carrito.");

        return "redirect:/cliente/compra/resumen";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Long idPlan, HttpSession session) {
        CarritoSesion.guardar(session,
                carritoService.quitar(CarritoSesion.obtener(session), idPlan));

        return "redirect:/cliente/compra/resumen";
    }
}