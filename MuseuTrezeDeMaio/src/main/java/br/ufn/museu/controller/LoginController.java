package br.ufn.museu.controller;

import br.ufn.museu.dao.UsuarioDAO;
import br.ufn.museu.model.Usuario;
import br.ufn.museu.util.SenhaUtil;
import br.ufn.museu.util.SessaoUsuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private Label lblMensagem;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void onEntrar() {

        String email = txtEmail.getText().trim();
        String senha = txtSenha.getText();

        if (email.isEmpty() || senha.isEmpty()) {

            lblMensagem.setText("Preencha todos os campos.");
            return;
        }

        try {

            Usuario usuario = usuarioDAO.buscarPorEmail(email);

            if (usuario == null
                    || !usuario.isAtivo()
                    || !SenhaUtil.verificarSenha(
                    senha, usuario.getSenha())) {

                lblMensagem.setText(
                        "Credenciais inválidas ou usuário inativo.");

                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/ufn/museu/view/PrincipalView.fxml"));


            SessaoUsuario.setUsuario(usuario);


            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) txtEmail.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Museu Treze de Maio");
            stage.centerOnScreen();

        } catch (SQLException | IOException e) {

            SessaoUsuario.encerrar();

            lblMensagem.setText("Não foi possível acessar o sistema.");
        }
    }
}