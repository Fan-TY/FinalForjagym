package com.sp.forjagym.service.compra;

import com.sp.forjagym.model.cliente.Tarjeta;

import java.util.List;

public interface TarjetaService {
    Tarjeta agregar(Long idCliente, String numero, String vencimiento, String cvv);
    void desvincular(Long idCliente, Long idTarjeta);
    List<Tarjeta> listarPorCliente(Long idCliente);
    Tarjeta buscarPorId(Long id);
    Tarjeta buscarPorNumero(String numeroTarjeta);
    List<Tarjeta> listar();
    void vincular(Long idCliente, Long idTarjeta);
    Tarjeta validarPago(Long idCliente, String numero, String vencimiento, String cvv);
}