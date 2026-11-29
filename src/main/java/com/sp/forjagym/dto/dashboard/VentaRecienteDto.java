package com.sp.forjagym.dto.dashboard;

public record VentaRecienteDto(String comprobante,
                               String cliente,
                               String plan,
                               String fecha,
                               String total) {
}