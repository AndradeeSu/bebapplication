
package com.project.store.models;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    @Autowired
    UsuarioDAO usuarioDAO;

    // Insere um usuário
    public int inserirUsuario(Usuario u) {
        return usuarioDAO.inserirUsuario(u);
    }

    // Obtém um usuário pelo ID
    public Usuario obterUsuario(int idUsuario) {
        return usuarioDAO.obterUsuario(idUsuario);
    }

    // Obtém um usuário pelo e-mail
    public Usuario obterPorEmail(String email) {
        return usuarioDAO.obterPorEmail(email);
    }

    // Obtém todos os usuários
    public List<Usuario> obterTodosUsuarios() {
        return usuarioDAO.obterTodosUsuarios();
    }
}
