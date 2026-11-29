package com.sp.forjagym.service.administrador.impl;

import com.sp.forjagym.Repository.cliente.ClienteRepository;
import com.sp.forjagym.Repository.compra.DetalleCompraRepository;
import com.sp.forjagym.Repository.planes.PlanRepository;
import com.sp.forjagym.dto.historial.ClienteHistorialDto;
import com.sp.forjagym.dto.historial.PagoHistorialDto;
import com.sp.forjagym.entity.compra.DetalleCompraEntity;
import com.sp.forjagym.mapper.historial.HistorialMapper;
import com.sp.forjagym.model.compra.EstadoSuscripcion;
import com.sp.forjagym.service.administrador.HistorialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class HistorialServiceImpl implements HistorialService {

    private final ClienteRepository clienteRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final PlanRepository planRepository;
    private final HistorialMapper historialMapper;

    public HistorialServiceImpl(ClienteRepository clienteRepository,
                                DetalleCompraRepository detalleCompraRepository,
                                PlanRepository planRepository,
                                HistorialMapper historialMapper) {
        this.clienteRepository = clienteRepository;
        this.detalleCompraRepository = detalleCompraRepository;
        this.planRepository = planRepository;
        this.historialMapper = historialMapper;
    }

    @Override
    public List<ClienteHistorialDto> clientes(Long idPlan, String estado, String dni) {
        Map<Long, DetalleCompraEntity> detallePorCliente = new HashMap<>();
        for (DetalleCompraEntity d : detalleCompraRepository.findAll()) {
            Long idCliente = d.getCompra().getClienteEntity().getId();
            detallePorCliente.merge(idCliente, d, this::masRelevante);
        }

        String dniBuscado = (dni == null) ? "" : dni.trim();

        return clienteRepository.findAll().stream()
                .map(c -> historialMapper.toClienteHistorialDto(c, detallePorCliente.get(c.getId())))
                .filter(f -> idPlan == null || idPlan.equals(f.getIdPlan()))
                .filter(f -> estado == null || estado.isBlank() || estado.equals(f.getEstado()))
                .filter(f -> dniBuscado.isEmpty() || dniBuscado.equals(f.getDni()))
                .sorted(Comparator.comparing(ClienteHistorialDto::getId).reversed())
                .toList();
    }

    @Override
    public List<PagoHistorialDto> pagos(Long idPlan, String dni) {
        String dniBuscado = (dni == null) ? "" : dni.trim();

        return detalleCompraRepository.findAll().stream()
                .map(historialMapper::toPagoHistorialDto)
                .filter(p -> idPlan == null || idPlan.equals(p.getIdPlan()))
                .filter(p -> dniBuscado.isEmpty() || dniBuscado.equals(p.getDni()))
                .sorted(Comparator.comparing(PagoHistorialDto::getFecha).reversed())
                .toList();
    }

    @Override
    public PagoHistorialDto boleta(Long idDetalle) {
        DetalleCompraEntity detalle = detalleCompraRepository.findById(idDetalle)
                .orElseThrow(() -> new IllegalArgumentException("La boleta no existe"));
        return historialMapper.toPagoHistorialDto(detalle);
    }

    @Override
    public Map<String, Long> activosPorPlan() {
        Map<String, Long> resumen = new LinkedHashMap<>();
        planRepository.findAll().forEach(p -> resumen.put(p.getNombre(), 0L));

        clientes(null, EstadoSuscripcion.ACTIVA.name(), null)
                .forEach(f -> resumen.merge(f.getPlan(), 1L, Long::sum));
        return resumen;
    }

    private DetalleCompraEntity masRelevante(DetalleCompraEntity a, DetalleCompraEntity b) {
        boolean aVigente = estaVigente(a);
        boolean bVigente = estaVigente(b);
        if (aVigente != bVigente) return aVigente ? a : b;
        return a.getId() > b.getId() ? a : b;
    }

    private boolean estaVigente(DetalleCompraEntity d) {
        return d.getEstado() == EstadoSuscripcion.ACTIVA
                && (d.getFechaFin() == null || !d.getFechaFin().isBefore(LocalDate.now()));
    }
}