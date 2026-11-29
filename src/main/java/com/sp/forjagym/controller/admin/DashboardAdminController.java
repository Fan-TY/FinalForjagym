package com.sp.forjagym.controller.admin;

//import com.sp.forjagym.Repository.cliente.ClienteRepository;
//import com.sp.forjagym.Repository.compra.CompraRepository;
//import com.sp.forjagym.Repository.planes.PlanRepository;
//import com.sp.forjagym.entity.compra.CompraEntity;
//import com.sp.forjagym.model.compra.EstadoCompra;
//import com.sp.forjagym.model.planes.EstadoPlan;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//@Controller
//@RequestMapping("/admin/dashboard")
//public class DashboardAdminController {
//
//    private final ClienteRepository clienteRepository;
//    private final PlanRepository planRepository;
//    private final CompraRepository compraRepository;
//
//    public DashboardAdminController(ClienteRepository clienteRepository,
//                                    PlanRepository planRepository,
//                                    CompraRepository compraRepository) {
//        this.clienteRepository = clienteRepository;
//        this.planRepository = planRepository;
//        this.compraRepository = compraRepository;
//    }
//
//    @GetMapping
//    public String dashboard(Model model) {
//        List<CompraEntity> pagadas = compraRepository.findAllByOrderByFechaDesc().stream()
//                .filter(c -> c.getEstado() == EstadoCompra.PAGADA)
//                .toList();
//
//        BigDecimal ingresos = pagadas.stream()
//                .map(CompraEntity::getTotal)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        model.addAttribute("totalClientes", clienteRepository.count());
//        model.addAttribute("planesActivos", planRepository.findByEstadoPlan(EstadoPlan.activo).size());
//        model.addAttribute("comprasPagadas", pagadas.size());
//        model.addAttribute("ingresos", ingresos);
//
//        return "admin/dashboard";
//    }
//}



import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/dashboard")
public class DashboardAdminController {

    @GetMapping
    public String dashboard() {
        return "admin/dashboard";
    }
}