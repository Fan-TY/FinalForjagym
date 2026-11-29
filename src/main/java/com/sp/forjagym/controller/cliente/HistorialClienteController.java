package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.service.compra.CompraService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente/historial")
public class HistorialClienteController {

    private final CompraService compraService;

    public HistorialClienteController(CompraService compraService) {
        this.compraService = compraService;
    }

    @GetMapping
    public String historial(HttpSession session, Model model) {
        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        model.addAttribute("compras", compraService.listarPorCliente(idCliente));

        return "cliente/historial";
    }

    @GetMapping("/{id}")
    public String comprobante(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        model.addAttribute("compra", compraService.buscarDeCliente(idCliente, id));
        model.addAttribute("nueva", false);

        return "cliente/comprobante";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            HttpSession session) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        compraService.ocultar(idCliente, id);

        return "redirect:/cliente/historial";
    }
}