package br.ufn.museu.controller;

import br.ufn.museu.dao.NoticiaDAO;
import br.ufn.museu.dao.CategoriaDAO;
import br.ufn.museu.model.Noticia;
import br.ufn.museu.model.Categoria;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class FeedController {

    @FXML
    private TextField txtPesquisa;

    @FXML
    private ComboBox<Categoria> cbCategoria;

    @FXML
    private TableView<Noticia> tableFeed;

    @FXML
    private TableColumn<Noticia, String> colTitulo;

    @FXML
    private TableColumn<Noticia, String> colResumo;

    @FXML
    private TableColumn<Noticia, String> colData;

    @FXML
    private TableColumn<Noticia, String> colDestaque;

    private final NoticiaDAO dao = new NoticiaDAO();

    private final CategoriaDAO categoriaDAO =
            new CategoriaDAO();

    private final ObservableList<Noticia> dados =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colTitulo.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getTitulo()));

        colResumo.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getResumo()));

        colData.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getDataPublicacao() == null
                                ? "-"
                                : c.getValue()
                                .getDataPublicacao().toString()));

        colDestaque.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().isDestaque()
                                ? "Sim" : "Não"));

        tableFeed.setItems(dados);

        try {

            cbCategoria.setItems(
                    FXCollections.observableArrayList(
                            categoriaDAO.listar()));

            dados.setAll(dao.listarPublicadas());

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    @FXML
    private void onPesquisar() {

        atualizarFeed();
    }

    @FXML
    private void onFiltrar() {

        atualizarFeed();
    }

    private void atualizarFeed() {

        String palavra = txtPesquisa.getText().trim();

        Categoria categoria = cbCategoria.getValue();

        try {

            List<Noticia> noticias;

            if (palavra.isEmpty()) {

                noticias = dao.listarPublicadas();

            } else {

                noticias = dao.buscarPorPalavraChave(palavra);
            }

            if (categoria != null) {

                noticias.removeIf(noticia ->
                        noticia.getIdCategoria()
                                != categoria.getId());
            }

            dados.setAll(noticias);

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    @FXML
    private void onLimparFiltro() {

        txtPesquisa.clear();

        cbCategoria.setValue(null);

        atualizarFeed();
    }

    @FXML
    private void onVisualizar() {

        Noticia selecionada = tableFeed
                .getSelectionModel().getSelectedItem();

        if (selecionada == null) {

            mensagem("Selecione uma notícia.");
            return;
        }

        try {

            Noticia noticia = dao.buscarPorId(
                    selecionada.getId());

            if (noticia == null
                    || !"PUBLICADA".equals(noticia.getStatus())) {

                mensagem("Notícia indisponível.");

                atualizarFeed();
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/br/ufn/museu/view/DetalheNoticiaView.fxml"));

            Parent root = loader.load();

            DetalheNoticiaController controller =
                    loader.getController();

            controller.carregarNoticia(noticia);

            Stage stage = new Stage();

            stage.setTitle(noticia.getTitulo());

            stage.setScene(new Scene(root));

            stage.show();

        } catch (IOException | SQLException e) {

            mensagem(e.getMessage());
        }
    }

    private void mensagem(String texto) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Feed");
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}
