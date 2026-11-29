package com.sp.forjagym.controller.admin;

import com.sp.forjagym.dto.dashboard.DashboardDatosDto;
import com.sp.forjagym.service.administrador.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/dashboard")
public class DashboardApiController {

    private final DashboardService dashboardService;

    public DashboardApiController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/datos")
    public DashboardDatosDto datos() {
        return dashboardService.datos();
    }
}