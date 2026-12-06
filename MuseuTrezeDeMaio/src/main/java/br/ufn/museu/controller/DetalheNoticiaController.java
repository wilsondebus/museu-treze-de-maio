package br.ufn.museu.controller;

import br.ufn.museu.dao.CategoriaDAO;
import br.ufn.museu.dao.UsuarioDAO;
import br.ufn.museu.model.Categoria;
import br.ufn.museu.model.Usuario;
import br.ufn.museu.model.Noticia;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class DetalheNoticiaController {

    @FXML
    private Label lblTitulo;

    @FXML
    private Label lblAutor;

    @FXML
    private Label lblCategoria;

    @FXML
    private Label lblData;

    @FXML
    private Label lblResumo;

    @FXML
    private TextArea txtTexto;

    @FXML
    private ImageView imgCapa;

    private final UsuarioDAO usuarioDAO =
            new UsuarioDAO();

    private final CategoriaDAO categoriaDAO =
            new CategoriaDAO();

    public void carregarNoticia(Noticia noticia) {

        lblTitulo.setText(noticia.getTitulo());

        lblResumo.setText(noticia.getResumo());

        txtTexto.setText(noticia.getTexto());

        if (noticia.getDataPublicacao() != null) {

            DateTimeFormatter formato =
                    DateTimeFormatter.ofPattern(
                            "dd/MM/yyyy HH:mm");

            lblData.setText(
                    noticia.getDataPublicacao()
                            .format(formato));
        }

        if (noticia.getImagem() != null) {

            imgCapa.setImage(
                    new Image(new ByteArrayInputStream(
                            noticia.getImagem())));
        }

        try {

            Usuario autor = usuarioDAO.buscarPorId(
                    noticia.getIdAutor());

            Categoria categoria =
                    categoriaDAO.buscarPorId(
                            noticia.getIdCategoria());

            lblAutor.setText(
                    autor == null
                            ? "Autor indisponível"
                            : autor.getNome());

            lblCategoria.setText(
                    categoria == null
                            ? "Sem categoria"
                            : categoria.getNome());

        } catch (SQLException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setContentText(e.getMessage());

            alert.showAndWait();
        }
    }

    @FXML
    private void onVoltar() {

        Stage stage = (Stage) lblTitulo
                .getScene().getWindow();

        stage.close();
    }
}