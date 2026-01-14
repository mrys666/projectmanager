package com.lvl.projectmanager.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.lvl.projectmanager.entity.Usuario;

public interface UsuarioService {

    Usuario registrarUsuario(Usuario usuario);

    Usuario buscarPorEmail(String email);

    Usuario actualizarUsuario(Usuario usuario, MultipartFile imagen) throws IOException;

}
