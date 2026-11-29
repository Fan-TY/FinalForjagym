package com.sp.forjagym.service.planes;

import com.sp.forjagym.model.planes.Categoria;

import java.util.List;

public interface CategoriaService {
    Categoria crear(String nombre, String descripcion);
    Categoria buscarPorId(Long id);
    List<Categoria> listar();
}