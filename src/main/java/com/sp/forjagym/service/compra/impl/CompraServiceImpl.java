package com.sp.forjagym.service.compra.impl;

import com.sp.forjagym.Repository.cliente.ClienteRepository;
import com.sp.forjagym.Repository.cliente.TarjetaRepository;
import com.sp.forjagym.Repository.compra.CompraRepository;
import com.sp.forjagym.Repository.planes.PlanRepository;
import com.sp.forjagym.entity.cliente.ClienteEntity;
import com.sp.forjagym.entity.cliente.TarjetaEntity;
import com.sp.forjagym.entity.compra.CompraEntity;
import com.sp.forjagym.entity.planes.PlanEntity;
import com.sp.forjagym.mapper.compra.CompraMapper;
import com.sp.forjagym.model.cliente.EstadoTarjeta;
import com.sp.forjagym.model.compra.Compra;
import com.sp.forjagym.model.compra.EstadoCompra;
import com.sp.forjagym.model.planes.EstadoPlan;
import com.sp.forjagym.service.compra.CompraService;
import com.sp.forjagym.service.compra.SuscripcionClienteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CompraServiceImpl implements CompraService {

    private final CompraRepository compraRepository;
    private final ClienteRepository clienteRepository;
    private final TarjetaRepository tarjetaRepository;
    private final PlanRepository planRepository;
    private final CompraMapper compraMapper;
    private final SuscripcionClienteService suscripcionClienteService;

    public CompraServiceImpl(CompraRepository compraRepository,
                             ClienteRepository clienteRepository,
                             TarjetaRepository tarjetaRepository,
                             PlanRepository planRepository,
                             CompraMapper compraMapper,
                             SuscripcionClienteService suscripcionClienteService) {
        this.compraRepository = compraRepository;
        this.clienteRepository = clienteRepository;
        this.tarjetaRepository = tarjetaRepository;
        this.planRepository = planRepository;
        this.compraMapper = compraMapper;
        this.suscripcionClienteService = suscripcionClienteService;
    }

    @Override
    @Transactional
    public Compra guardar(Compra compra, Long idTarjeta) {
        validar(compra);
        if (idTarjeta == null) {
            throw new IllegalArgumentException("Debe indicar la tarjeta de pago");
        }
        return registrarCompra(compra.getCliente().getId(), idTarjeta, compra.getTotal());
    }

    @Override
    @Transactional
    public Compra comprarSuscripcion(Long idCliente, Long idTarjeta, Long idSuscripcion) {
        return comprarSuscripciones(idCliente, idTarjeta, List.of(idSuscripcion));
    }

    @Override
    @Transactional
    public Compra comprarSuscripciones(Long idCliente, Long idTarjeta, List<Long> idPlanes) {
        if (idPlanes == null || idPlanes.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }

        Set<Long> categorias = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Long idPlan : idPlanes) {
            suscripcionClienteService.validarCategoriaDisponible(idCliente, idPlan);

            PlanEntity plan = planRepository.findById(idPlan)
                    .orElseThrow(() -> new IllegalArgumentException("El plan no existe"));

            if (plan.getEstadoPlan() != EstadoPlan.activo) {
                throw new IllegalStateException("El plan " + plan.getNombre() + " ya no está disponible");
            }

            if (!categorias.add(plan.getCategoriaEntity().getId())) {
                throw new IllegalStateException("No puedes comprar más de un plan de la categoría "
                        + plan.getCategoriaEntity().getNombre());
            }

            total = total.add(plan.getPrecio());
        }

        return registrarCompra(idCliente, idTarjeta, total);
    }

    @Override
    @Transactional(readOnly = true)
    public Compra buscarPorId(Long id) {
        return compraRepository.findById(id)
                .map(compraMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("La compra no existe"));
    }

    @Override
    @Transactional(readOnly = true)
    public Compra buscarDeCliente(Long idCliente, Long idCompra) {
        CompraEntity compra = buscarEntidadDeCliente(idCliente, idCompra);
        return compraMapper.toModel(compra);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compra> listar() {
        return compraMapper.toModelList(compraRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compra> listarPorCliente(Long idCliente) {
        return compraMapper.toModelList(
                compraRepository.findByClienteEntity_IdAndOcultaFalseOrderByFechaDesc(idCliente));
    }

    @Override
    @Transactional
    public void ocultar(Long idCliente, Long idCompra) {
        CompraEntity compra = buscarEntidadDeCliente(idCliente, idCompra);
        compra.setOculta(true);
        compraRepository.save(compra);
    }

    private CompraEntity buscarEntidadDeCliente(Long idCliente, Long idCompra) {
        CompraEntity compra = compraRepository.findById(idCompra)
                .orElseThrow(() -> new IllegalArgumentException("La compra no existe"));
        if (!compra.getClienteEntity().getId().equals(idCliente) || compra.isOculta()) {
            throw new IllegalArgumentException("La compra no existe");
        }
        return compra;
    }

    private Compra registrarCompra(Long idCliente, Long idTarjeta, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El total debe ser mayor a cero");
        }
        ClienteEntity cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("El cliente no existe"));
        TarjetaEntity tarjeta = tarjetaRepository.findByIdAndClienteEntity_Id(idTarjeta, idCliente)
                .orElseThrow(() -> new IllegalArgumentException("La tarjeta no pertenece al cliente"));
        if (tarjeta.getEstado() != EstadoTarjeta.activo) {
            throw new IllegalStateException("La tarjeta no está activa");
        }
        if (tarjeta.getFechaExpiracion() != null
                && YearMonth.from(tarjeta.getFechaExpiracion()).isBefore(YearMonth.now())) {
            throw new IllegalStateException("La tarjeta está vencida");
        }
        descontarSaldo(tarjeta, total);

        CompraEntity entity = new CompraEntity();
        entity.setClienteEntity(cliente);
        entity.setTarjetaEnmascarada(tarjeta.getNumeroEnmascarado());
        entity.setTotal(total);
        entity.setFecha(LocalDateTime.now());
        entity.setEstado(EstadoCompra.PAGADA);
        return compraMapper.toModel(compraRepository.save(entity));
    }

    private void descontarSaldo(TarjetaEntity tarjeta, BigDecimal total) {
        BigDecimal saldo = tarjeta.getSaldo() == null ? BigDecimal.ZERO : tarjeta.getSaldo();
        if (saldo.compareTo(total) < 0) {
            throw new IllegalStateException("Saldo insuficiente en la tarjeta");
        }
        tarjeta.setSaldo(saldo.subtract(total));
        tarjetaRepository.save(tarjeta);
    }

    private void validar(Compra compra) {
        if (compra == null) {
            throw new IllegalArgumentException("La compra es obligatoria");
        }
        if (compra.getCliente() == null || compra.getCliente().getId() == null) {
            throw new IllegalArgumentException("La compra debe tener un cliente");
        }
        if (compra.getTotal() == null || compra.getTotal().signum() <= 0) {
            throw new IllegalArgumentException("El total debe ser mayor a cero");
        }
    }
}