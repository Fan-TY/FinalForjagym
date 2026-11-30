package com.sp.forjagym.controller.admin;

import com.sp.forjagym.model.admin.HorarioAdmin;
import com.sp.forjagym.service.administrador.AdministradorService;
import com.sp.forjagym.service.administrador.HorarioAdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/perfil")
public class PerfilAdminController {

    private final AdministradorService administradorService;
    private final HorarioAdminService horarioAdminService;

    public PerfilAdminController(AdministradorService administradorService,
                                 HorarioAdminService horarioAdminService) {
        this.administradorService = administradorService;
        this.horarioAdminService = horarioAdminService;
    }

    @GetMapping
    public String perfil(HttpSession session, Model model) {
        Long idAdmin = (Long) session.getAttribute("idAdmin");

        if (idAdmin == null) {
            return "redirect:/admin/login";
        }

        List<HorarioAdmin> horarios = horarioAdminService.listarPorAdministrador(idAdmin).stream()
                .sorted(Comparator.comparing(HorarioAdmin::getDiaSemana)
                        .thenComparing(HorarioAdmin::getHoraInicio))
                .toList();

        model.addAttribute("admin", administradorService.buscarPorId(idAdmin));
        model.addAttribute("horarios", horarios);

        return "admin/perfil";
    }
}