package com.lvl.projectmanager.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.lvl.projectmanager.entity.Usuario;
import com.lvl.projectmanager.repository.UsuarioRepository;
import com.lvl.projectmanager.service.UsuarioService;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email).orElse(null);
    }

    @Override
    public Usuario actualizarUsuario(Usuario usuarioEditado, MultipartFile imagen) throws IOException {

        // 1. Buscamos el usuario actual en BD para no perder datos que no vengan en el
        // form (como el password)
        Usuario usuarioActual = usuarioRepository.findById(usuarioEditado.getId()).orElseThrow();

        // 2. Actualizamos datos básicos
        usuarioActual.setNombre(usuarioEditado.getNombre());

        // 3. Lógica de la Imagen
        if (!imagen.isEmpty()) {
            // Creamos la carpeta "uploads" si no existe
            Path directorioImagenes = Paths.get("uploads");
            if (!Files.exists(directorioImagenes)) {
                Files.createDirectories(directorioImagenes);
            }

            // Generamos nombre único para evitar colisiones (ej: usuario sube "foto.jpg" y
            // otro también)
            String nombreArchivo = UUID.randomUUID().toString() + "_" + imagen.getOriginalFilename();

            // Ruta final del archivo
            Path rutaArchivo = directorioImagenes.resolve(nombreArchivo);

            // Guardamos el archivo en disco
            Files.copy(imagen.getInputStream(), rutaArchivo, StandardCopyOption.REPLACE_EXISTING);

            // Guardamos el nombre del archivo en la BD (Usuario)
            usuarioActual.setFotoPerfil(nombreArchivo);
        }

        return usuarioRepository.save(usuarioActual);

    }

}
