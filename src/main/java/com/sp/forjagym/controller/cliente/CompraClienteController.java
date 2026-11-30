package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.controller.CarritoSesion;
import com.sp.forjagym.dto.compra.CarritoResumenDto;
import com.sp.forjagym.dto.compra.PagoDto;
import com.sp.forjagym.service.compra.CarritoService;
import com.sp.forjagym.service.compra.TarjetaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/compra")
public class CompraClienteController {

    private final CarritoService carritoService;
    private final TarjetaService tarjetaService;

    public CompraClienteController(CarritoService carritoService,
                                   TarjetaService tarjetaService) {
        this.carritoService = carritoService;
        this.tarjetaService = tarjetaService;
    }

    @GetMapping("/resumen")
    public String resumen(HttpSession session, Model model) {
        model.addAttribute("carrito", carritoService.resumir(CarritoSesion.obtener(session)));
        return "cliente/compra_resumen";
    }

    @GetMapping("/pago")
    public String pago(HttpSession session, Model model) {
        CarritoResumenDto carrito = carritoService.resumir(CarritoSesion.obtener(session));

        if (carrito.isVacio()) {
            return "redirect:/cliente/planes";
        }

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        model.addAttribute("pago", new PagoDto());
        model.addAttribute("carrito", carrito);
        model.addAttribute("tarjetas", tarjetaService.listarPorCliente(idCliente));

        return "cliente/compra_pago";
    }
}