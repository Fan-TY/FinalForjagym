package com.sp.forjagym.dto.compra;

import com.sp.forjagym.model.planes.Plan;

import java.math.BigDecimal;
import java.util.List;

public class CarritoResumenDto {

    private final List<Plan> planes;
    private final BigDecimal total;

    public CarritoResumenDto(List<Plan> planes, BigDecimal total) {
        this.planes = planes;
        this.total = total;
    }

    public List<Plan> getPlanes() {
        return planes;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public boolean isVacio() {
        return planes == null || planes.isEmpty();
    }
}