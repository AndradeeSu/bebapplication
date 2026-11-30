
package com.project.store.models;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    @Autowired
    ClienteDAO clienteDAO;

    @Autowired
    UsuarioDAO usuarioDAO;

    // INSERT de usuário e cliente
    @Transactional
    public int cadastrarClienteEUsuario(String nome, String email, String senhaHash,
            String telefone, String cep, String logradouro, String numero,
            String complemento, String bairro, String cidade, String uf) {

        if (usuarioDAO.obterPorEmail(email) != null) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }

        Usuario usuario = new Usuario(nome, email, senhaHash, "CLIENTE");
        int idUsuario = usuarioDAO.inserirUsuario(usuario);

        Cliente cliente = new Cliente(idUsuario, telefone, cep, logradouro,
                numero, complemento, bairro, cidade, uf);

        return clienteDAO.inserirCliente(cliente);
    }

    // SELECT de um cliente pelo ID
    public Cliente obterCliente(int idCliente) {
        return clienteDAO.obterCliente(idCliente);
    }

    // SELECT de um cliente pelo ID do usuário
    public Cliente obterPorUsuarioId(int idUsuario) {
        return clienteDAO.obterPorUsuarioId(idUsuario);
    }

    // SELECT de todos os clientes
    public List<Cliente> obterTodosClientes() {
        return clienteDAO.obterTodosClientes();
    }

}
