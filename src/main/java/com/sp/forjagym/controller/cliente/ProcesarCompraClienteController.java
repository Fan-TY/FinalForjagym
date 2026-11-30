package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.CarritoSesion;
import com.sp.forjagym.dto.compra.CarritoResumenDto;
import com.sp.forjagym.dto.compra.PagoDto;
import com.sp.forjagym.model.cliente.Tarjeta;
import com.sp.forjagym.model.compra.Compra;
import com.sp.forjagym.service.compra.CarritoService;
import com.sp.forjagym.service.compra.CompraClienteService;
import com.sp.forjagym.service.compra.TarjetaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cliente/compra")
public class ProcesarCompraClienteController {

    private final CarritoService carritoService;
    private final TarjetaService tarjetaService;
    private final CompraClienteService compraClienteService;

    public ProcesarCompraClienteController(
            CarritoService carritoService,
            TarjetaService tarjetaService,
            CompraClienteService compraClienteService) {
        this.carritoService = carritoService;
        this.tarjetaService = tarjetaService;
        this.compraClienteService = compraClienteService;
    }

    @PostMapping("/pago")
    public String procesarPago(
            PagoDto pago,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        List<Long> carrito = CarritoSesion.obtener(session);

        if (carrito.isEmpty()) {
            return "redirect:/cliente/planes";
        }

        if (!pago.isAceptaTerminos()) {
            model.addAttribute("error", "Debes aceptar los términos y condiciones.");
            return cargarPago(idCliente, carrito, pago, model);
        }

        try {
            List<Tarjeta> registradas = tarjetaService.listarPorCliente(idCliente);
            Long tarjetaSeleccionada;

            if (!registradas.isEmpty()) {
                tarjetaSeleccionada = registradas.get(0).getId();
            } else {
                Tarjeta tarjeta = tarjetaService.agregar(
                        idCliente,
                        pago.numeroSinEspacios(),
                        pago.getVencimiento(),
                        pago.getCvv()
                );
                tarjetaSeleccionada = tarjeta.getId();
            }

            Compra compra = compraClienteService.comprarPlanes(idCliente, carrito, tarjetaSeleccionada);

            CarritoSesion.vaciar(session);

            redirectAttributes.addFlashAttribute("mensaje", "Tu compra se realizó correctamente.");

            return "redirect:/cliente/historial/" + compra.getId();

        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return cargarPago(idCliente, carrito, pago, model);
        }
    }

    private String cargarPago(
            Long idCliente,
            List<Long> carrito,
            PagoDto pago,
            Model model) {

        CarritoResumenDto resumen = carritoService.resumir(carrito);

        model.addAttribute("pago", pago);
        model.addAttribute("carrito", resumen);
        model.addAttribute("tarjetas", tarjetaService.listarPorCliente(idCliente));

        return "cliente/compra_pago";
    }
}