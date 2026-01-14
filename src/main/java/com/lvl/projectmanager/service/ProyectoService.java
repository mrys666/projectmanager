package com.lvl.projectmanager.service;

import java.util.List;

import com.lvl.projectmanager.entity.Proyecto;
import com.lvl.projectmanager.entity.Usuario;

public interface ProyectoService {

    List<Proyecto> obtenerProyectosPorUsuario(Usuario usuario, String palabraClave);

    Proyecto guardarProyecto(Proyecto proyecto);

    Proyecto obtenerProyectoPorId(Long id);

    void eliminarProyecto(Long id);

    void agregarColaborador(Long proyectoId, String emailColaborador, Usuario solicitante);

    void eliminarColaborador(Long proyectoId, Long usuarioId, Usuario solicitante);

}