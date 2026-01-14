package com.lvl.projectmanager.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.lvl.projectmanager.entity.Proyecto;
import com.lvl.projectmanager.entity.Usuario;
import com.lvl.projectmanager.service.ProyectoService;
import com.lvl.projectmanager.service.UsuarioService;

@Controller
public class ProyectoController {

    @Autowired
    private ProyectoService proyectoService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal, @RequestParam(required = false) String keyword) {

        String email = principal.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email);

        List<Proyecto> proyectos = proyectoService.obtenerProyectosPorUsuario(usuario, keyword);

        model.addAttribute("usuario", usuario);
        model.addAttribute("proyectos", proyectos);
        model.addAttribute("keyword", keyword);

        return "dashboard";
    }

    @GetMapping("/proyectos/nuevo")
    public String crearProyecto(Model model) {
        model.addAttribute("proyecto", new Proyecto());
        return "proyecto_form";
    }

    @PostMapping("/proyectos/guardar")
    public String guardarProyecto(@ModelAttribute Proyecto proyectoForm, Principal principal) {
        String email = principal.getName();
        Usuario usuarioLogueado = usuarioService.buscarPorEmail(email);

        if (proyectoForm.getId() != null) {
            // --- CASO 1: EDICIÓN ---

            // 1. Buscamos el proyecto original en la BD
            Proyecto proyectoDB = proyectoService.obtenerProyectoPorId(proyectoForm.getId());

            // 2. SEGURIDAD: Verificamos que quien edita sea parte del equipo
            if (!proyectoDB.esParteDelEquipo(usuarioLogueado)) {
                return "redirect:/dashboard?error=NoTienesPermiso";
            }

            // 3. Actualizamos SOLO los campos que vienen del formulario
            // (Mantenemos intactos: creador y lista de colaboradores)
            proyectoDB.setNombre(proyectoForm.getNombre());
            proyectoDB.setDescripcion(proyectoForm.getDescripcion());
            proyectoDB.setFechaInicio(proyectoForm.getFechaInicio());
            proyectoDB.setFechaFin(proyectoForm.getFechaFin());
            proyectoDB.setEstado(proyectoForm.getEstado());

            // 4. Guardamos la versión actualizada
            proyectoService.guardarProyecto(proyectoDB);

        } else {
            // --- CASO 2: CREACIÓN (Proyecto nuevo) ---

            // Aquí sí asignamos al logueado como dueño
            proyectoForm.setCreador(usuarioLogueado);
            proyectoService.guardarProyecto(proyectoForm);
        }

        return "redirect:/dashboard";
    }

    @GetMapping("/proyectos/editar/{id}")
    public String editarProyecto(@PathVariable Long id, Model model, Principal principal) {
        Proyecto proyecto = proyectoService.obtenerProyectoPorId(id);
        Usuario usuario = usuarioService.buscarPorEmail(principal.getName());
        if (proyecto == null || !proyecto.esParteDelEquipo(usuario)) {
            return "redirect:/dashboard?error=ProyectoNoExiste";
        }
        model.addAttribute("proyecto", proyecto);
        return "proyecto_form";
    }

    @GetMapping("/proyectos/eliminar/{id}")
    public String eliminarProyecto(@PathVariable Long id, Principal principal) {
        Proyecto proyecto = proyectoService.obtenerProyectoPorId(id);
        String email = principal.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email);
        if (proyecto != null && proyecto.getCreador().getId().equals(usuario.getId())) {
            proyectoService.eliminarProyecto(id);
        } else {
            return "redirect:/dashboard?error=ProyectoNoExiste";
        }
        return "redirect:/dashboard";
    }

    // Endpoint para procesar la invitación
    @PostMapping("/proyectos/colaboradores/agregar")
    public String agregarColaborador(@RequestParam Long proyectoId,
            @RequestParam String email,
            Principal principal,
            RedirectAttributes flash) { // RedirectAttributes sirve para mensajes flash
        try {
            Usuario solicitante = usuarioService.buscarPorEmail(principal.getName());
            proyectoService.agregarColaborador(proyectoId, email, solicitante);
            flash.addFlashAttribute("exito", "Colaborador agregado correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/proyectos/editar/" + proyectoId;
    }

    @GetMapping("/proyectos/colaboradores/eliminar/{proyectoId}/{usuarioId}")
    public String eliminarColaborador(@PathVariable Long proyectoId,
            @PathVariable Long usuarioId,
            Principal principal,
            RedirectAttributes flash) {
        try {
            Usuario solicitante = usuarioService.buscarPorEmail(principal.getName());
            proyectoService.eliminarColaborador(proyectoId, usuarioId, solicitante);
            flash.addFlashAttribute("exito", "Colaborador eliminado correctamente.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        // Redirigimos de vuelta a la edición del mismo proyecto
        return "redirect:/proyectos/editar/" + proyectoId;
    }

}
