package com.lvl.projectmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lvl.projectmanager.entity.Proyecto;
import com.lvl.projectmanager.entity.Usuario;

@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {

    List<Proyecto> findByCreador(Usuario creador);

    List<Proyecto> findByNombreContainingIgnoreCase(String nombre);

    List<Proyecto> findByCreadorAndNombreContainingIgnoreCase(Usuario creador, String nombre);

    // Buscar proyectos donde el usuario es Creador O está en la lista de
    // Colaboradores
    // DISTINCT es importante para que no traiga duplicados si fuera el caso
    List<Proyecto> findDistinctByCreadorOrColaboradoresContaining(Usuario creador, Usuario colaborador);

    // Versión con buscador (Filtro por nombre + (Creador O Colaborador))
    List<Proyecto> findDistinctByNombreContainingIgnoreCaseAndCreadorOrNombreContainingIgnoreCaseAndColaboradoresContaining(
            String nombre1, Usuario creador, String nombre2, Usuario colaborador);

}
