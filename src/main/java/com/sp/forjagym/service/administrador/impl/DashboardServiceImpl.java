package com.sp.forjagym.service.administrador.impl;

import com.sp.forjagym.Repository.cliente.ClienteRepository;
import com.sp.forjagym.Repository.compra.CompraRepository;
import com.sp.forjagym.Repository.compra.DetalleCompraRepository;
import com.sp.forjagym.Repository.planes.PlanRepository;
import com.sp.forjagym.dto.dashboard.DashboardDatosDto;
import com.sp.forjagym.dto.dashboard.VentaRecienteDto;
import com.sp.forjagym.entity.compra.CompraEntity;
import com.sp.forjagym.entity.compra.DetalleCompraEntity;
import com.sp.forjagym.model.compra.EstadoCompra;
import com.sp.forjagym.model.compra.EstadoSuscripcion;
import com.sp.forjagym.model.planes.EstadoPlan;
import com.sp.forjagym.service.administrador.ContabilidadService;
import com.sp.forjagym.service.administrador.DashboardService;
import com.sp.forjagym.service.administrador.HistorialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int MAX_VENTAS = 8;

    private final ClienteRepository clienteRepository;
    private final PlanRepository planRepository;
    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final ContabilidadService contabilidadService;
    private final HistorialService historialService;

    public DashboardServiceImpl(ClienteRepository clienteRepository,
                                PlanRepository planRepository,
                                CompraRepository compraRepository,
                                DetalleCompraRepository detalleCompraRepository,
                                ContabilidadService contabilidadService,
                                HistorialService historialService) {
        this.clienteRepository = clienteRepository;
        this.planRepository = planRepository;
        this.compraRepository = compraRepository;
        this.detalleCompraRepository = detalleCompraRepository;
        this.contabilidadService = contabilidadService;
        this.historialService = historialService;
    }

    @Override
    public DashboardDatosDto datos() {
        List<CompraEntity> pagadas = compraRepository.findAllByOrderByFechaDesc().stream()
                .filter(c -> c.getEstado() == EstadoCompra.PAGADA)
                .toList();

        BigDecimal ingresos = pagadas.stream()
                .map(CompraEntity::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<VentaRecienteDto> ultimas = pagadas.stream()
                .limit(MAX_VENTAS)
                .map(this::toVenta)
                .toList();

        return new DashboardDatosDto(
                LocalTime.now().format(HORA),
                clienteRepository.count(),
                planRepository.findByEstadoPlan(EstadoPlan.activo).size(),
                pagadas.size(),
                dinero(ingresos),
                contabilidadService.resumen(),
                contabilidadService.graficos(),
                historialService.activosPorPlan(),
                suscripcionesPorEstado(),
                ultimas);
    }

    private Map<String, Long> suscripcionesPorEstado() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        for (EstadoSuscripcion e : EstadoSuscripcion.values()) {
            resultado.put(e.name(), 0L);
        }

        LocalDate hoy = LocalDate.now();
        for (DetalleCompraEntity d : detalleCompraRepository.findAll()) {
            if (d.getCompra().getEstado() != EstadoCompra.PAGADA) continue;

            boolean vencida = d.getEstado() == EstadoSuscripcion.ACTIVA
                    && d.getFechaFin() != null
                    && d.getFechaFin().isBefore(hoy);
            EstadoSuscripcion estado = vencida ? EstadoSuscripcion.VENCIDA : d.getEstado();
            resultado.merge(estado.name(), 1L, Long::sum);
        }
        return resultado;
    }

    private VentaRecienteDto toVenta(CompraEntity c) {
        String planes = c.getDetalles().stream()
                .map(d -> d.getPlanEntity().getNombre())
                .collect(Collectors.joining(", "));

        return new VentaRecienteDto(
                "B001-" + String.format("%06d", c.getId()),
                c.getClienteEntity().getNombre() + " " + c.getClienteEntity().getApellido(),
                planes,
                c.getFecha().format(FECHA),
                dinero(c.getTotal()));
    }

    private String dinero(BigDecimal valor) {
        return String.format(Locale.US, "S/ %,.2f", valor);
    }
}