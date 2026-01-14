package com.lvl.projectmanager.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lvl.projectmanager.entity.Proyecto;
import com.lvl.projectmanager.entity.Usuario;
import com.lvl.projectmanager.repository.ProyectoRepository;
import com.lvl.projectmanager.repository.UsuarioRepository;
import com.lvl.projectmanager.service.ProyectoService;

@Service
public class ProyectoServiceImpl implements ProyectoService {

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Proyecto guardarProyecto(Proyecto proyecto) {
        return proyectoRepository.save(proyecto);
    }

    @Override
    public Proyecto obtenerProyectoPorId(Long id) {
        return proyectoRepository.findById(id).orElse(null);
    }

    @Override
    public void eliminarProyecto(Long id) {
        proyectoRepository.deleteById(id);
    }

    @Override
    public void agregarColaborador(Long proyectoId, String emailColaborador, Usuario solicitante) {
        Proyecto proyecto = proyectoRepository.findById(proyectoId).orElseThrow();

        // Solo el creador puede invitar gente
        if (!proyecto.getCreador().getId().equals(solicitante.getId())) {
            throw new RuntimeException("No tienes permiso para invitar colaboradores.");
        }

        // Buscamos al futuro colaborador
        Usuario nuevoColaborador = usuarioRepository.findByEmail(emailColaborador)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ese email."));

        // Lo agregamos
        proyecto.agregarColaborador(nuevoColaborador);
        proyectoRepository.save(proyecto);
    }

    // 2. Actualizar el método de obtener proyectos (Dashboard)
    @Override
    public List<Proyecto> obtenerProyectosPorUsuario(Usuario usuario, String palabraClave) {
        if (palabraClave != null && !palabraClave.isEmpty()) {
            List<Proyecto> todos = proyectoRepository.findDistinctByCreadorOrColaboradoresContaining(usuario, usuario);
            return todos.stream()
                    .filter(p -> p.getNombre().toLowerCase().contains(palabraClave.toLowerCase()))
                    .toList();
        }
        return proyectoRepository.findDistinctByCreadorOrColaboradoresContaining(usuario, usuario);
    }

    @Override
    public void eliminarColaborador(Long proyectoId, Long usuarioId, Usuario solicitante) {
        Proyecto proyecto = proyectoRepository.findById(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        // 1. SEGURIDAD: Solo el Creador puede eliminar gente
        if (!proyecto.getCreador().getId().equals(solicitante.getId())) {
            throw new RuntimeException("Solo el dueño del proyecto puede eliminar colaboradores.");
        }

        // 2. Eliminamos al colaborador de la lista usando removeIf (más seguro con IDs)
        // Buscamos si existe alguien en la lista con ese ID y lo sacamos
        boolean eliminado = proyecto.getColaboradores().removeIf(c -> c.getId().equals(usuarioId));

        if (!eliminado) {
            throw new RuntimeException("El usuario no era colaborador de este proyecto.");
        }

        proyectoRepository.save(proyecto);
    }

}
