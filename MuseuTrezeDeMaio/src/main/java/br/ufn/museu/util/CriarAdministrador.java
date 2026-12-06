package br.ufn.museu.util;

import br.ufn.museu.dao.UsuarioDAO;
import br.ufn.museu.model.Usuario;

import java.sql.SQLException;
import java.util.Scanner;

public class CriarAdministrador {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        UsuarioDAO dao = new UsuarioDAO();

        System.out.print("Nome do administrador: ");
        String nome = scanner.nextLine();

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        if (nome.isBlank() || !email.contains("@")
                || senha.length() < 8) {

            System.out.println("Dados inválidos.");
            scanner.close();
            return;
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);

        usuario.setSenha(
                SenhaUtil.gerarHash(senha));

        usuario.setPerfil("ADMINISTRADOR");

        usuario.setAtivo(true);

        try {

            if (dao.buscarPorEmail(email) != null) {

                System.out.println("E-mail já cadastrado.");

            } else {

                dao.inserir(usuario);

                System.out.println(
                        "Administrador criado com sucesso!");
            }

        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }

        scanner.close();
    }
}
