package com.sp.forjagym.entity.planes;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categorias")
public class CategoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50, unique = true)
    private String nombre;

    @Column(nullable = false, length = 200, unique = true)
    private String descripcion;

    @OneToMany(mappedBy = "categoriaEntity")
    private List<PlanEntity> planes = new ArrayList<>();

    public CategoriaEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<PlanEntity> getPlanes() {
        return planes;
    }

    public void setPlanes(List<PlanEntity> planes) {
        this.planes = planes;
    }
}