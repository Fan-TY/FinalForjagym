package com.sp.forjagym.controller.admin;

import com.sp.forjagym.service.planes.CategoriaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
public class CategoriaAdminController {

    private final CategoriaService categoriaService;

    public CategoriaAdminController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping("/crear")
    public String crear(@RequestParam String nombre,
                        @RequestParam String descripcion,
                        RedirectAttributes redirectAttributes) {
        try {
            categoriaService.crear(nombre, descripcion);
            redirectAttributes.addFlashAttribute("exito", "La categoría se creó correctamente.");
        } catch (IllegalArgumentException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/planes?vista=categorias";
    }
}