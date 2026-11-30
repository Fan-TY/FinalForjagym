package com.sp.forjagym.controller.admin;

import com.sp.forjagym.dto.planes.PlanDto;
import com.sp.forjagym.model.planes.EstadoPlan;
import com.sp.forjagym.model.planes.Plan;
import com.sp.forjagym.service.planes.CategoriaService;
import com.sp.forjagym.service.planes.PlanService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/planes")
public class PlanAdminController {

    private static final String BENEFICIO_REPETIDO =
            "Alguno de los beneficios ya existe en otro plan. Usa una descripción distinta.";

    private final PlanService planService;
    private final CategoriaService categoriaService;

    public PlanAdminController(PlanService planService, CategoriaService categoriaService) {
        this.planService = planService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String planes(@RequestParam(defaultValue = "planes") String vista, Model model) {
        model.addAttribute("vista", vista);
        model.addAttribute("planes", planService.listarTodos());
        model.addAttribute("categorias", categoriaService.listar());
        return "admin/planes";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        model.addAttribute("plan", new PlanDto());
        return datosFormulario(model, null, "/admin/planes/crear", "CREAR PLAN");
    }

    @PostMapping("/crear")
    public String guardar(@Valid @ModelAttribute("plan") PlanDto plan,
                          BindingResult resultado,
                          @RequestParam(required = false) Long idCategoria,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        Long idAdmin = (Long) session.getAttribute("idAdmin");

        if (idAdmin == null) {
            return "redirect:/admin/login";
        }

        if (resultado.hasErrors()) {
            return datosFormulario(model, idCategoria, "/admin/planes/crear", "CREAR PLAN");
        }

        try {
            planService.crear(plan, idCategoria, idAdmin);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return datosFormulario(model, idCategoria, "/admin/planes/crear", "CREAR PLAN");
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", BENEFICIO_REPETIDO);
            return datosFormulario(model, idCategoria, "/admin/planes/crear", "CREAR PLAN");
        }

        redirectAttributes.addFlashAttribute("exito", "El plan se creó correctamente.");
        return "redirect:/admin/planes";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            PlanDto dto = planService.buscarDtoPorId(id);
            Plan plan = planService.buscarPorId(id);
            Long idCategoria = plan.getCategoria() == null ? null : plan.getCategoria().getId();

            model.addAttribute("plan", dto);
            return datosFormulario(model, idCategoria, "/admin/planes/" + id + "/editar", "EDITAR PLAN");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/planes";
        }
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("plan") PlanDto plan,
                             BindingResult resultado,
                             @RequestParam(required = false) Long idCategoria,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        String accion = "/admin/planes/" + id + "/editar";

        if (resultado.hasErrors()) {
            return datosFormulario(model, idCategoria, accion, "EDITAR PLAN");
        }

        try {
            planService.actualizar(id, plan, idCategoria);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return datosFormulario(model, idCategoria, accion, "EDITAR PLAN");
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", BENEFICIO_REPETIDO);
            return datosFormulario(model, idCategoria, accion, "EDITAR PLAN");
        }

        redirectAttributes.addFlashAttribute("exito", "El plan se actualizó correctamente.");
        return "redirect:/admin/planes";
    }

    private String datosFormulario(Model model, Long idCategoria, String accion, String titulo) {
        model.addAttribute("accion", accion);
        model.addAttribute("titulo", titulo);
        model.addAttribute("estados", EstadoPlan.values());
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("idCategoria", idCategoria);
        return "admin/plan_form";
    }
}