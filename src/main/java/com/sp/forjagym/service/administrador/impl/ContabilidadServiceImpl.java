package com.sp.forjagym.service.administrador.impl;

import com.sp.forjagym.Repository.compra.CompraRepository;
import com.sp.forjagym.dto.dashboard.GraficoLinealDto;
import com.sp.forjagym.dto.dashboard.MetricaDashboardDto;
import com.sp.forjagym.dto.dashboard.ResumenDashboardDto;
import com.sp.forjagym.entity.compra.CompraEntity;
import com.sp.forjagym.mapper.dashboard.DashboardMapper;
import com.sp.forjagym.model.compra.EstadoCompra;
import com.sp.forjagym.service.administrador.ContabilidadService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ContabilidadServiceImpl implements ContabilidadService {

    private static final int DIAS_SEMANA = DashboardMapper.DIAS_SEMANA;
    private static final int TOTAL_DIAS = DashboardMapper.TOTAL_DIAS;

    private final CompraRepository compraRepository;
    private final DashboardMapper dashboardMapper;

    public ContabilidadServiceImpl(CompraRepository compraRepository, DashboardMapper dashboardMapper) {
        this.compraRepository = compraRepository;
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    public ResumenDashboardDto resumen() {
        Datos d = calcular();

        List<MetricaDashboardDto> metricas = List.of(
                metrica("ingresos", "Ingresos de la semana", d.ingresos(), d, true, "bi-cash-coin", "success"),
                metrica("usuarios", "Usuarios registrados", d.usuarios(), d, false, "bi-person-plus-fill", "primary"),
                metrica("boletas", "Boletas generadas", d.boletas(), d, false, "bi-receipt", "danger"),
                metrica("suscripciones", "Suscripciones contratadas", d.suscripciones(), d, false, "bi-box-seam-fill", "info"));

        return dashboardMapper.toResumen(d.lunes(), metricas);
    }

    @Override
    public Map<String, GraficoLinealDto> graficos() {
        Datos d = calcular();
        String periodo = " durante la presente semana";
        Map<String, GraficoLinealDto> graficos = new LinkedHashMap<>();

        graficos.put("ingresos", dashboardMapper.toGrafico(
                "Ingresos (S/.)" + periodo,
                "Dinero cobrado cada día, de lunes a domingo, según las compras pagadas",
                "S/", "Ingresos", d.etiquetas(), d.ingresos(), d.diaHoy()));

        graficos.put("usuarios", dashboardMapper.toGrafico(
                "Usuarios registrados" + periodo,
                "Clientes cuya primera compra fue ese día (las renovaciones no cuentan)",
                "usuarios", "Usuarios registrados", d.etiquetas(), d.usuarios(), d.diaHoy()));

        graficos.put("boletas", dashboardMapper.toGrafico(
                "Boletas generadas" + periodo,
                "Una boleta por cada compra pagada, incluidas las renovaciones",
                "boletas", "Boletas", d.etiquetas(), d.boletas(), d.diaHoy()));

        graficos.put("suscripciones", dashboardMapper.toGrafico(
                "Suscripciones contratadas" + periodo,
                "Planes contratados cada día, renovaciones incluidas",
                "suscripciones", "Suscripciones", d.etiquetas(), d.suscripciones(), d.diaHoy()));

        return graficos;
    }

    private record Datos(LocalDate lunes, int diaHoy, List<String> etiquetas,
                         double[] ingresos, double[] boletas, double[] usuarios, double[] suscripciones) {
    }

    private Datos calcular() {
        LocalDate hoy = LocalDate.now();
        LocalDate lunes = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lunesPasado = lunes.minusWeeks(1);

        LocalDateTime desde = lunesPasado.atStartOfDay();
        LocalDateTime hasta = lunes.plusDays(6).atTime(LocalTime.MAX);

        double[] ingresos = new double[TOTAL_DIAS];
        double[] boletas = new double[TOTAL_DIAS];
        double[] suscripciones = new double[TOTAL_DIAS];
        for (CompraEntity c : compraRepository.findByEstadoAndFechaBetween(EstadoCompra.PAGADA, desde, hasta)) {
            int dia = indiceDia(lunesPasado, c.getFecha().toLocalDate());
            if (dia < 0) continue;
            ingresos[dia] += c.getTotal().doubleValue();
            boletas[dia] += 1;
            suscripciones[dia] += c.getDetalles().size();
        }

        Map<Long, LocalDate> primeraCompra = new HashMap<>();
        for (CompraEntity c : compraRepository.findAllByOrderByFechaDesc()) {
            if (c.getEstado() != EstadoCompra.PAGADA) continue;
            primeraCompra.merge(c.getClienteEntity().getId(), c.getFecha().toLocalDate(),
                    (a, b) -> a.isBefore(b) ? a : b);
        }
        double[] usuarios = new double[TOTAL_DIAS];
        for (LocalDate fecha : primeraCompra.values()) {
            int dia = indiceDia(lunesPasado, fecha);
            if (dia >= 0) usuarios[dia] += 1;
        }

        return new Datos(lunes, hoy.getDayOfWeek().getValue() - 1, dashboardMapper.toEtiquetas(lunes),
                ingresos, boletas, usuarios, suscripciones);
    }

    private MetricaDashboardDto metrica(String clave, String titulo, double[] serie, Datos d,
                                        boolean dinero, String icono, String color) {
        double actual = sumar(serie, DIAS_SEMANA, DIAS_SEMANA + d.diaHoy());
        double anterior = sumar(serie, 0, d.diaHoy());
        return dashboardMapper.toMetrica(clave, titulo, actual, anterior, dinero, icono, color);
    }

    private double sumar(double[] serie, int desde, int hasta) {
        double total = 0;
        for (int i = desde; i <= hasta; i++) total += serie[i];
        return total;
    }

    private int indiceDia(LocalDate lunesPasado, LocalDate fecha) {
        long dia = ChronoUnit.DAYS.between(lunesPasado, fecha);
        return (dia >= 0 && dia < TOTAL_DIAS) ? (int) dia : -1;
    }
}