package br.ufn.museu.controller;

import br.ufn.museu.dao.UsuarioDAO;
import br.ufn.museu.model.Usuario;
import br.ufn.museu.util.SenhaUtil;
import br.ufn.museu.util.SessaoUsuario;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class PerfilController {

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenhaAtual;

    @FXML
    private PasswordField txtNovaSenha;

    @FXML
    private PasswordField txtConfirmarSenha;

    private final UsuarioDAO dao = new UsuarioDAO();

    @FXML
    public void initialize() {

        Usuario usuario = SessaoUsuario.getUsuario();

        if (usuario != null) {

            txtNome.setText(usuario.getNome());

            txtEmail.setText(usuario.getEmail());
        }
    }

    @FXML
    private void onSalvar() {

        Usuario sessao = SessaoUsuario.getUsuario();

        if (sessao == null) {

            return;
        }

        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();

        String senhaAtual = txtSenhaAtual.getText();
        String novaSenha = txtNovaSenha.getText();
        String confirmarSenha = txtConfirmarSenha.getText();

        if (nome.isEmpty() || !email.contains("@")) {

            mensagem("Informe nome e e-mail válidos.");
            return;
        }

        try {

            Usuario usuario = dao.buscarPorId(sessao.getId());

            if (usuario == null || !usuario.isAtivo()) {

                mensagem("Usuário indisponível.");
                return;
            }

            if (!novaSenha.isEmpty()
                    || !confirmarSenha.isEmpty()) {

                if (!SenhaUtil.verificarSenha(
                        senhaAtual, usuario.getSenha())) {

                    mensagem("Senha atual incorreta.");
                    return;
                }

                if (novaSenha.length() < 8) {

                    mensagem("A nova senha deve possuir "
                            + "pelo menos 8 caracteres.");
                    return;
                }

                if (!novaSenha.equals(confirmarSenha)) {

                    mensagem("As senhas não coincidem.");
                    return;
                }
            }

            usuario.setNome(nome);
            usuario.setEmail(email);

            dao.atualizarPerfil(usuario);

            if (!novaSenha.isEmpty()) {

                dao.atualizarSenha(
                        usuario.getId(),
                        SenhaUtil.gerarHash(novaSenha));
            }

            SessaoUsuario.setUsuario(
                    dao.buscarPorId(usuario.getId()));

            txtSenhaAtual.clear();
            txtNovaSenha.clear();
            txtConfirmarSenha.clear();

            mensagem("Perfil atualizado com sucesso.");

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    private void mensagem(String texto) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Meu perfil");
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}