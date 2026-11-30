package com.sp.forjagym.controller.admin;

import com.sp.forjagym.model.compra.Compra;
import com.sp.forjagym.service.cliente.ClienteService;
import com.sp.forjagym.service.compra.CompraService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;

@Controller
@RequestMapping("/admin/historial")
public class HistorialAdminController {

    private final CompraService compraService;
    private final ClienteService clienteService;

    public HistorialAdminController(CompraService compraService, ClienteService clienteService) {
        this.compraService = compraService;
        this.clienteService = clienteService;
    }

    @GetMapping
    public String historial(@RequestParam(defaultValue = "compras") String vista, Model model) {
        model.addAttribute("vista", vista);
        model.addAttribute("compras", compraService.listar().stream()
                .sorted(Comparator.comparing(Compra::getFecha, Comparator.reverseOrder()))
                .toList());
        model.addAttribute("clientes", clienteService.listarTodos());
        return "admin/historial";
    }
}