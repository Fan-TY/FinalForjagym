package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.SesionClave;
import com.sp.forjagym.dto.compra.PagoDto;
import com.sp.forjagym.model.cliente.Tarjeta;
import com.sp.forjagym.model.compra.Compra;
import com.sp.forjagym.service.compra.CompraClienteService;
import com.sp.forjagym.service.compra.TarjetaService;
import com.sp.forjagym.service.planes.PlanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente/compra")
public class ProcesarCompraClienteController {

    private final PlanService planService;
    private final TarjetaService tarjetaService;
    private final CompraClienteService compraClienteService;

    public ProcesarCompraClienteController(
            PlanService planService,
            TarjetaService tarjetaService,
            CompraClienteService compraClienteService) {
        this.planService = planService;
        this.tarjetaService = tarjetaService;
        this.compraClienteService = compraClienteService;
    }

    @PostMapping("/pago")
    public String procesarPago(
            @RequestParam(required = false) Long idTarjeta,
            PagoDto pago,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long idPlan = (Long) session.getAttribute(
                SesionClave.PLAN_SELECCIONADO
        );

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        if (idPlan == null) {
            return "redirect:/cliente/planes";
        }

        if (!pago.isAceptaTerminos()) {
            model.addAttribute("error",
                    "Debes aceptar los términos y condiciones.");
            return cargarPago(idCliente, idPlan, pago, model);
        }

        try {
            Long tarjetaSeleccionada;

            if (idTarjeta != null) {

                boolean perteneceAlCliente = tarjetaService
                        .listarPorCliente(idCliente)
                        .stream()
                        .anyMatch(t -> t.getId().equals(idTarjeta));

                if (!perteneceAlCliente) {
                    model.addAttribute("error",
                            "La tarjeta seleccionada no es válida.");
                    return cargarPago(idCliente, idPlan, pago, model);
                }

                tarjetaSeleccionada = idTarjeta;

            } else {

                Tarjeta tarjeta = tarjetaService.agregar(
                        idCliente,
                        pago.numeroSinEspacios(),
                        pago.getVencimiento(),
                        pago.getCvv()
                );

                tarjetaSeleccionada = tarjeta.getId();
            }

            Compra compra = compraClienteService.comprarPlan(
                    idCliente,
                    idPlan,
                    tarjetaSeleccionada
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Tu compra se realizó correctamente."
            );

            return "redirect:/cliente/historial/" + compra.getId();

        } catch (IllegalArgumentException | IllegalStateException e) {

            model.addAttribute("error", e.getMessage());

            return cargarPago(idCliente, idPlan, pago, model);
        }
    }

    private String cargarPago(
            Long idCliente,
            Long idPlan,
            PagoDto pago,
            Model model) {

        model.addAttribute("pago", pago);
        model.addAttribute("plan", planService.buscarPorId(idPlan));
        model.addAttribute("tarjetas",
                tarjetaService.listarPorCliente(idCliente));

        return "cliente/compra_pago";
    }
}
