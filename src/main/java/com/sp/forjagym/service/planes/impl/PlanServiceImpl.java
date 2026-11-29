package com.sp.forjagym.service.planes.impl;

import com.sp.forjagym.Repository.admin.AdminRepository;
import com.sp.forjagym.Repository.planes.CategoriaRepository;
import com.sp.forjagym.Repository.planes.PlanRepository;
import com.sp.forjagym.dto.planes.PlanDto;
import com.sp.forjagym.entity.admin.AdminEntity;
import com.sp.forjagym.entity.planes.CategoriaEntity;
import com.sp.forjagym.entity.planes.PlanEntity;
import com.sp.forjagym.mapper.planes.PlanMapper;
import com.sp.forjagym.model.planes.EstadoPlan;
import com.sp.forjagym.model.planes.Plan;
import com.sp.forjagym.service.planes.PlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PlanServiceImpl implements PlanService {

    private static final int DURACION_MAXIMA_DIAS = 365;

    private final PlanRepository planRepository;
    private final AdminRepository adminRepository;
    private final CategoriaRepository categoriaRepository;
    private final PlanMapper planMapper;

    public PlanServiceImpl(PlanRepository planRepository,
                           AdminRepository adminRepository,
                           CategoriaRepository categoriaRepository,
                           PlanMapper planMapper) {
        this.planRepository = planRepository;
        this.adminRepository = adminRepository;
        this.categoriaRepository = categoriaRepository;
        this.planMapper = planMapper;
    }

    @Override
    @Transactional
    public Plan crear(PlanDto dto, Long idCategoria, Long idAdmin) {
        AdminEntity admin = adminRepository.findById(idAdmin)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado"));
        validar(dto);
        PlanEntity entity = planMapper.toEntity(dto, admin);
        entity.setCategoriaEntity(buscarCategoria(idCategoria));
        return planMapper.toModel(planRepository.save(entity));
    }

    @Override
    @Transactional
    public Plan actualizar(Long id, PlanDto dto, Long idCategoria) {
        PlanEntity existente = buscarEntidad(id);
        validar(dto);
        planMapper.actualizar(existente, dto);
        existente.setCategoriaEntity(buscarCategoria(idCategoria));
        return planMapper.toModel(planRepository.save(existente));
    }

    @Override
    @Transactional(readOnly = true)
    public Plan buscarPorId(Long id) {
        return planMapper.toModel(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PlanDto buscarDtoPorId(Long id) {
        return planMapper.toDto(buscarEntidad(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Plan> listarTodos() {
        return planMapper.toModelList(planRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Plan> listarPlanesActivos() {
        return planMapper.toModelList(planRepository.findByEstadoPlan(EstadoPlan.activo));
    }

    private void validar(PlanDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El plan es obligatorio");
        }
        if (dto.getNombre() == null || dto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El plan necesita un nombre");
        }
        dto.setNombre(dto.getNombre().trim());
        if (dto.getNombre().length() > 50) {
            throw new IllegalArgumentException("El nombre no puede superar los 50 caracteres");
        }
        if (dto.getPrecio() == null || dto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio del plan tiene que ser mayor a 0");
        }
        if (dto.getDuracionDias() == null
                || dto.getDuracionDias() < 1
                || dto.getDuracionDias() > DURACION_MAXIMA_DIAS) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y " + DURACION_MAXIMA_DIAS + " días");
        }
        if (dto.getBeneficios() == null
                || dto.getBeneficios().replaceAll("[\\s\\-*•✓✔]", "").isEmpty()) {
            throw new IllegalArgumentException("El plan debe tener al menos un beneficio");
        }
        if (dto.getEstadoPlan() == null) {
            dto.setEstadoPlan(EstadoPlan.inactivo);
        }
    }

    private CategoriaEntity buscarCategoria(Long idCategoria) {
        if (idCategoria == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría");
        }
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new IllegalArgumentException("La categoría no existe"));
    }

    private PlanEntity buscarEntidad(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El plan no existe"));
    }
}