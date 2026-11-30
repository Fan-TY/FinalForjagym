package com.sp.forjagym.service.compra.impl;

import com.sp.forjagym.model.compra.Compra;
import com.sp.forjagym.service.compra.BoletaService;
import com.sp.forjagym.service.compra.CompraClienteService;
import com.sp.forjagym.service.compra.CompraService;
import com.sp.forjagym.service.compra.TarjetaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompraClienteServiceImpl implements CompraClienteService {

    private final TarjetaService tarjetaService;
    private final CompraService compraService;
    private final BoletaService boletaService;

    public CompraClienteServiceImpl(TarjetaService tarjetaService,
                                    CompraService compraService,
                                    BoletaService boletaService) {
        this.tarjetaService = tarjetaService;
        this.compraService = compraService;
        this.boletaService = boletaService;
    }

    @Override
    @Transactional
    public Compra comprarPlan(Long idCliente, Long idPlan, Long idTarjeta) {
        return comprarPlanes(idCliente, List.of(idPlan), idTarjeta);
    }

    @Override
    @Transactional
    public Compra comprarPlanes(Long idCliente, List<Long> idPlanes, Long idTarjeta) {
        tarjetaService.vincular(idCliente, idTarjeta);
        Compra compra = compraService.comprarSuscripciones(idCliente, idTarjeta, idPlanes);
        for (Long idPlan : idPlanes) {
            boletaService.generarParaCompra(compra.getId(), idPlan);
        }
        return compra;
    }
}