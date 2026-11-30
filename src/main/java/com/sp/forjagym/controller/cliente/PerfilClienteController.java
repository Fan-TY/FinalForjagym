package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.service.cliente.ClienteService;
import com.sp.forjagym.service.compra.SuscripcionClienteService;
import com.sp.forjagym.service.compra.TarjetaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente/perfil")
public class PerfilClienteController {

    private final ClienteService clienteService;
    private final TarjetaService tarjetaService;
    private final SuscripcionClienteService suscripcionClienteService;

    public PerfilClienteController(
            ClienteService clienteService,
            TarjetaService tarjetaService,
            SuscripcionClienteService suscripcionClienteService) {
        this.clienteService = clienteService;
        this.tarjetaService = tarjetaService;
        this.suscripcionClienteService = suscripcionClienteService;
    }

    @GetMapping
    public String perfil(HttpSession session, Model model) {
        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        model.addAttribute("cliente", clienteService.buscarPorId(idCliente));
        model.addAttribute("tarjetas", tarjetaService.listarPorCliente(idCliente));
        model.addAttribute("suscripcionesActivas",
                suscripcionClienteService.listarActivasPorCliente(idCliente));

        return "cliente/perfil";
    }

    @PostMapping("/actualizar")
    public String actualizar(
            @RequestParam String telefono,
            @RequestParam String contactoEmergencia,
            @RequestParam(required = false) String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        try {
            clienteService.actualizarContacto(idCliente, telefono, contactoEmergencia, password);
            redirectAttributes.addFlashAttribute("exito", "Tus datos se actualizaron correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cliente/perfil";
    }

    @PostMapping("/tarjetas/agregar")
    public String agregarTarjeta(
            @RequestParam String numeroTarjeta,
            @RequestParam String vencimiento,
            @RequestParam String cvv,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        try {
            tarjetaService.agregar(idCliente, numeroTarjeta, vencimiento, cvv);
            redirectAttributes.addFlashAttribute("exito", "La tarjeta se agregó correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cliente/perfil";
    }

    @PostMapping("/tarjetas/eliminar")
    public String eliminarTarjeta(
            @RequestParam Long idTarjeta,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        try {
            tarjetaService.desvincular(idCliente, idTarjeta);
            redirectAttributes.addFlashAttribute("exito", "La tarjeta se eliminó correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cliente/perfil";
    }

    @PostMapping("/cancelar-plan")
    public String cancelarPlan(
            @RequestParam Long idDetalle,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long idCliente = (Long) session.getAttribute("idCliente");

        if (idCliente == null) {
            return "redirect:/cliente/login";
        }

        boolean esDelCliente = suscripcionClienteService.listarActivasPorCliente(idCliente).stream()
                .anyMatch(d -> d.getId().equals(idDetalle));

        if (!esDelCliente) {
            redirectAttributes.addFlashAttribute("error", "La suscripción no existe.");
            return "redirect:/cliente/perfil";
        }

        suscripcionClienteService.cancelar(idDetalle);
        redirectAttributes.addFlashAttribute("exito", "Tu plan se canceló correctamente.");

        return "redirect:/cliente/perfil";
    }
}