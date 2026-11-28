package com.sp.forjagym.service.compra.impl;

import com.sp.forjagym.Repository.compra.CompraRepository;
import com.sp.forjagym.Repository.compra.DetalleCompraRepository;
import com.sp.forjagym.Repository.planes.PlanRepository;
import com.sp.forjagym.entity.compra.CompraEntity;
import com.sp.forjagym.entity.compra.DetalleCompraEntity;
import com.sp.forjagym.entity.planes.PlanEntity;
import com.sp.forjagym.mapper.compra.DetalleCompraMapper;
import com.sp.forjagym.model.compra.DetalleCompra;
import com.sp.forjagym.model.compra.EstadoSuscripcion;
import com.sp.forjagym.service.compra.SuscripcionClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Cada DETALLE_COMPRA es una suscripción del cliente
@Service
@Transactional
public class SuscripcionClienteServiceImpl implements SuscripcionClienteService {

    private final DetalleCompraRepository detalleCompraRepository;
    private final CompraRepository compraRepository;
    private final PlanRepository planRepository;
    private final DetalleCompraMapper detalleCompraMapper;

    public SuscripcionClienteServiceImpl(DetalleCompraRepository detalleCompraRepository,
                                         CompraRepository compraRepository,
                                         PlanRepository planRepository,
                                         DetalleCompraMapper detalleCompraMapper) {
        this.detalleCompraRepository = detalleCompraRepository;
        this.compraRepository = compraRepository;
        this.planRepository = planRepository;
        this.detalleCompraMapper = detalleCompraMapper;
    }

    // La regla "una sola suscripción activa" ya se valida en CompraService.comprarSuscripcion.
    // Si BoletaService ya creó el detalle de esta compra, solo se deja ACTIVA; si no existe, se crea.
    @Override
    public DetalleCompra activarDesdeCompra(Long idCliente, Long idSuscripcion, Long idCompra) {
        CompraEntity compra = compraRepository.findById(idCompra)
                .orElseThrow(() -> new IllegalArgumentException("La compra no existe"));
        if (!compra.getClienteEntity().getId().equals(idCliente)) {
            throw new IllegalArgumentException("La compra no pertenece al cliente");
        }

        List<DetalleCompraEntity> existentes = detalleCompraRepository.findByCompra_Id(idCompra);
        DetalleCompraEntity detalle;
        if (existentes.isEmpty()) {
            PlanEntity plan = planRepository.findById(idSuscripcion)
                    .orElseThrow(() -> new IllegalArgumentException("El plan no existe"));
            detalle = new DetalleCompraEntity();
            detalle.setCompra(compra);
            detalle.setPlanEntity(plan);
            detalle.setPrecioUnitario(plan.getPrecio());
            detalle.setFechaInicio(LocalDate.now());
            detalle.setFechaFin(LocalDate.now().plusDays(plan.getDuracionDias()));
        } else {
            detalle = existentes.get(0);
        }
        detalle.setEstado(EstadoSuscripcion.ACTIVA);
        return detalleCompraMapper.toModel(detalleCompraRepository.save(detalle));
    }

    @Override
    @Transactional(readOnly = true)
    public DetalleCompra buscarPorId(Long id) {
        return detalleCompraMapper.toModel(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleCompra> listarPorCliente(Long idCliente) {
        return detalleCompraMapper.toModelList(detalleCompraRepository.findByCompra_ClienteEntity_Id(idCliente));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleCompra> listarActivasPorCliente(Long idCliente) {
        return detalleCompraMapper.toModelList(activasVigentes(idCliente));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean tieneActiva(Long idCliente) {
        return !activasVigentes(idCliente).isEmpty();
    }

    // No se borra: solo pasa a CANCELADA
    @Override
    public DetalleCompra cancelar(Long id) {
        DetalleCompraEntity detalle = buscarEntidad(id);
        detalle.setEstado(EstadoSuscripcion.CANCELADA);
        return detalleCompraMapper.toModel(detalleCompraRepository.save(detalle));
    }

    @Override
    @Transactional(readOnly = true)
    public DetalleCompra buscarPorCompra(Long idCompra) {
        return detalleCompraRepository.findByCompra_Id(idCompra).stream()
                .findFirst()
                .map(detalleCompraMapper::toModel)
                .orElse(null);
    }

    // ACTIVA y que todavía no pasó su fecha de fin
    private List<DetalleCompraEntity> activasVigentes(Long idCliente) {
        LocalDate hoy = LocalDate.now();
        return detalleCompraRepository
                .findByCompra_ClienteEntity_IdAndEstado(idCliente, EstadoSuscripcion.ACTIVA).stream()
                .filter(d -> d.getFechaFin() == null || !d.getFechaFin().isBefore(hoy))
                .toList();
    }

    private DetalleCompraEntity buscarEntidad(Long id) {
        return detalleCompraRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La suscripción no existe"));
    }
}