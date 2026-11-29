package com.sp.forjagym.service.planes.impl;

import com.sp.forjagym.Repository.planes.CategoriaRepository;
import com.sp.forjagym.entity.planes.CategoriaEntity;
import com.sp.forjagym.mapper.planes.CategoriaMapper;
import com.sp.forjagym.model.planes.Categoria;
import com.sp.forjagym.service.planes.CategoriaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository, CategoriaMapper categoriaMapper) {
        this.categoriaRepository = categoriaRepository;
        this.categoriaMapper = categoriaMapper;
    }

    @Override
    @Transactional
    public Categoria crear(String nombre, String descripcion) {
        String n = limpiar(nombre);
        String d = limpiar(descripcion);
        if (n.isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio");
        }
        if (n.length() > 50) {
            throw new IllegalArgumentException("El nombre no puede superar los 50 caracteres");
        }
        if (d.isEmpty()) {
            throw new IllegalArgumentException("La descripción de la categoría es obligatoria");
        }
        if (d.length() > 200) {
            throw new IllegalArgumentException("La descripción no puede superar los 200 caracteres");
        }
        if (categoriaRepository.existsByNombre(n)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }
        CategoriaEntity entity = new CategoriaEntity();
        entity.setNombre(n);
        entity.setDescripcion(d);
        try {
            return categoriaMapper.toModel(categoriaRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre o descripción");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .map(categoriaMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("La categoría no existe"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAll().stream()
                .map(categoriaMapper::toModel)
                .toList();
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
    }
}