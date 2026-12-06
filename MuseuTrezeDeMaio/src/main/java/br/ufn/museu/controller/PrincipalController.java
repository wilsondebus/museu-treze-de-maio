package br.ufn.museu.controller;

import br.ufn.museu.model.Usuario;
import br.ufn.museu.util.SessaoUsuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {

    @FXML
    private BorderPane painelPrincipal;

    @FXML
    private Label lblUsuario;

    @FXML
    private Button btnUsuarios;

    @FXML
    private Button btnCategorias;

    @FXML
    private Button btnNoticias;

    @FXML
    public void initialize() {

        Usuario usuario = SessaoUsuario.getUsuario();

        if (usuario == null) {

            return;
        }

        lblUsuario.setText(
                usuario.getNome() + " - "
                        + usuario.getPerfil());

        boolean administrador =
                SessaoUsuario.isAdministrador();

        btnUsuarios.setVisible(administrador);
        btnUsuarios.setManaged(administrador);

        btnCategorias.setVisible(administrador);
        btnCategorias.setManaged(administrador);

        boolean podeGerenciar =
                SessaoUsuario.podeGerenciarNoticias();

        btnNoticias.setVisible(podeGerenciar);
        btnNoticias.setManaged(podeGerenciar);

        onFeed();
    }

    @FXML
    private void onUsuarios() {

        if (SessaoUsuario.isAdministrador()) {

            abrirTela("UsuarioView.fxml");
        }
    }

    @FXML
    private void onCategorias() {

        if (SessaoUsuario.isAdministrador()) {

            abrirTela("CategoriaView.fxml");
        }
    }

    @FXML
    private void onNoticias() {

        if (SessaoUsuario.podeGerenciarNoticias()) {

            abrirTela("NoticiaView.fxml");
        }
    }

    @FXML
    private void onFeed() {

        abrirTela("FeedView.fxml");
    }

    @FXML
    private void onPerfil() {

        abrirTela("PerfilView.fxml");
    }

    @FXML
    private void onSair() {

        try {

            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/br/ufn/museu/view/LoginView.fxml"));

            SessaoUsuario.encerrar();

            Stage stage = (Stage) painelPrincipal
                    .getScene().getWindow();

            stage.setScene(new Scene(root));

            stage.centerOnScreen();

        } catch (IOException e) {

            mensagem(e.getMessage());
        }
    }

    private void abrirTela(String arquivo) {

        try {

            Parent tela = FXMLLoader.load(
                    getClass().getResource(
                            "/br/ufn/museu/view/" + arquivo));

            painelPrincipal.setCenter(tela);

        } catch (IOException e) {

            mensagem("Erro ao abrir a tela: "
                    + e.getMessage());
        }
    }

    private void mensagem(String texto) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}