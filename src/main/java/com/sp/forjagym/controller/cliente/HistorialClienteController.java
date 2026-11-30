package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.service.compra.CompraService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
            Model model,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        try {
            model.addAttribute("compra", compraService.buscarDeCliente(idCliente, id));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/historial";
        }

        model.addAttribute("nueva", model.containsAttribute("mensaje"));

        return "cliente/comprobante";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        try {
            compraService.ocultar(idCliente, id);
            redirectAttributes.addFlashAttribute("exito", "La compra se eliminó del historial.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cliente/historial";
    }
}