package com.sp.forjagym.controller.cliente;

import com.sp.forjagym.dto.cliente.RegistroClienteDto;
import com.sp.forjagym.model.cliente.Cliente;
import com.sp.forjagym.service.cliente.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/cliente/registro")
public class RegistroClienteController {

    private static final int LONGITUD_MINIMA_PASSWORD = 8;

    private final ClienteService clienteService;

    public RegistroClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String registro(Model model) {
        model.addAttribute("registro", new RegistroClienteDto());
        return "cliente/registro";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("registro") RegistroClienteDto registro,
                            BindingResult resultado,
                            @RequestParam String password,
                            Model model) {
        if (resultado.hasErrors()) {
            return "cliente/registro";
        }

        if (password == null || password.length() < LONGITUD_MINIMA_PASSWORD) {
            model.addAttribute("error",
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_PASSWORD + " caracteres.");
            return "cliente/registro";
        }

        registro.normalizar();

        try {
            Cliente cliente = new Cliente(
                    null,
                    registro.getCorreo(),
                    registro.getNombre(),
                    registro.getApellido(),
                    registro.getDni(),
                    registro.getTelefono(),
                    registro.getFechaNacimiento(),
                    registro.getContactoEmergencia(),
                    password,
                    List.of()
            );
            clienteService.registrar(cliente);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "cliente/registro";
        }

        return "redirect:/cliente/login?registrado";
    }
}