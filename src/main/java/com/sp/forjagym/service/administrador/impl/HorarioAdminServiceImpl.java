package com.sp.forjagym.service.administrador.impl;

import com.sp.forjagym.Repository.admin.AdminRepository;
import com.sp.forjagym.Repository.admin.HorarioAdminRepository;
import com.sp.forjagym.entity.admin.AdminEntity;
import com.sp.forjagym.entity.admin.HorarioAdminEntity;
import com.sp.forjagym.mapper.admin.HorarioAdminMapper;
import com.sp.forjagym.model.admin.HorarioAdmin;
import com.sp.forjagym.service.administrador.HorarioAdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;

@Service
@Transactional
public class HorarioAdminServiceImpl implements HorarioAdminService {

    private final HorarioAdminRepository horarioAdminRepository;
    private final AdminRepository adminRepository;
    private final HorarioAdminMapper horarioAdminMapper;

    public HorarioAdminServiceImpl(HorarioAdminRepository horarioAdminRepository,
                                   AdminRepository adminRepository,
                                   HorarioAdminMapper horarioAdminMapper) {
        this.horarioAdminRepository = horarioAdminRepository;
        this.adminRepository = adminRepository;
        this.horarioAdminMapper = horarioAdminMapper;
    }

    @Override
    public HorarioAdmin registrar(HorarioAdmin horario) {
        if (horario.getAdmin() == null || horario.getAdmin().getId() == null) {
            throw new IllegalArgumentException("El horario necesita un administrador");
        }
        if (!horario.getHoraInicio().isBefore(horario.getHoraFin())) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora fin");
        }
        AdminEntity admin = adminRepository.findById(horario.getAdmin().getId())
                .orElseThrow(() -> new IllegalArgumentException("El administrador no existe"));

        HorarioAdminEntity guardado = horarioAdminRepository.save(horarioAdminMapper.toEntity(horario, admin));
        return horarioAdminMapper.toModel(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioAdmin> listarPorAdministrador(Long administradorId) {
        return horarioAdminRepository.findByAdminEntity_Id(administradorId).stream()
                .map(horarioAdminMapper::toModel)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioAdmin> listarPorDia(DayOfWeek dia) {
        return horarioAdminRepository.findByDiaSemana(dia).stream()
                .map(horarioAdminMapper::toModel)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioAdmin buscarPorId(Long id) {
        return horarioAdminRepository.findById(id)
                .map(horarioAdminMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("El horario no existe"));
    }

    @Override
    public void eliminar(Long id) {
        if (!horarioAdminRepository.existsById(id)) {
            throw new IllegalArgumentException("El horario no existe");
        }
        horarioAdminRepository.deleteById(id);
    }
}