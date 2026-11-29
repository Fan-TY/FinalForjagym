package com.sp.forjagym.controller.admin;

import com.sp.forjagym.controller.DatosDePrueba;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin/historial")
public class HistorialAdminController {

    @GetMapping
    public String historial(@RequestParam(defaultValue = "compras") String vista, Model model) {
        model.addAttribute("vista", vista);
        model.addAttribute("compras", List.of(DatosDePrueba.compra()));
        model.addAttribute("clientes", List.of(DatosDePrueba.cliente()));
        return "admin/historial";
    }
}