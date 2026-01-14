package com.lvl.projectmanager.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;

import com.lvl.projectmanager.entity.enums.EstadoProyecto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "proyectos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    private EstadoProyecto estado = EstadoProyecto.PLANIFICACION;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicio;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario creador;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "proyecto_colaboradores", joinColumns = @JoinColumn(name = "proyecto_id"), inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    private Set<Usuario> colaboradores = new HashSet<>();

    // Método helper para agregar colaboradores fácilmente
    public void agregarColaborador(Usuario usuario) {
        this.colaboradores.add(usuario);
    }

    // Método helper para saber si un usuario es parte del equipo (Dueño o
    // Colaborador)
    public boolean esParteDelEquipo(Usuario usuario) {
        return this.creador.getId().equals(usuario.getId()) ||
                this.colaboradores.stream().anyMatch(c -> c.getId().equals(usuario.getId()));
    }

}
