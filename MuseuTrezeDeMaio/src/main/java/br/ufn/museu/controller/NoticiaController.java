package br.ufn.museu.controller;

import br.ufn.museu.dao.NoticiaDAO;
import br.ufn.museu.dao.CategoriaDAO;
import br.ufn.museu.model.Noticia;
import br.ufn.museu.model.Categoria;
import br.ufn.museu.util.SessaoUsuario;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.sql.SQLException;

public class NoticiaController {

    @FXML
    private TextField txtId;

    @FXML
    private TextField txtTitulo;

    @FXML
    private TextArea txtResumo;

    @FXML
    private TextArea txtTexto;

    @FXML
    private ComboBox<Categoria> cbCategoria;

    @FXML
    private CheckBox chkDestaque;

    @FXML
    private ImageView imgCapa;

    @FXML
    private TableView<Noticia> tableNoticias;

    @FXML
    private TableColumn<Noticia, Integer> colId;

    @FXML
    private TableColumn<Noticia, String> colTitulo;

    @FXML
    private TableColumn<Noticia, String> colStatus;

    @FXML
    private TableColumn<Noticia, String> colData;

    private final NoticiaDAO dao = new NoticiaDAO();

    private final CategoriaDAO categoriaDAO =
            new CategoriaDAO();

    private final ObservableList<Noticia> dados =
            FXCollections.observableArrayList();

    private byte[] imagem;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c ->
                new SimpleIntegerProperty(
                        c.getValue().getId()).asObject());

        colTitulo.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getTitulo()));

        colStatus.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getStatus()));

        colData.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getDataPublicacao() == null
                                ? "-"
                                : c.getValue()
                                .getDataPublicacao().toString()));

        tableNoticias.setItems(dados);

        tableNoticias.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, antigo, selecionado) ->
                        preencherFormulario(selecionado));

        if (SessaoUsuario.podeGerenciarNoticias()) {

            carregarCategorias();
            carregarNoticias();
        }
    }

    @FXML
    private void onNovo() {

        tableNoticias.getSelectionModel().clearSelection();

        txtId.clear();
        txtTitulo.clear();
        txtResumo.clear();
        txtTexto.clear();

        cbCategoria.setValue(null);

        chkDestaque.setSelected(false);

        imgCapa.setImage(null);

        imagem = null;
    }

    @FXML
    private void onSelecionarImagem() {

        FileChooser seletor = new FileChooser();

        seletor.setTitle("Selecionar imagem de capa");

        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Imagens", "*.png", "*.jpg", "*.jpeg"));

        File arquivo = seletor.showOpenDialog(
                txtTitulo.getScene().getWindow());

        if (arquivo != null) {

            try {

                if (arquivo.length() > 5 * 1024 * 1024) {

                    mensagem("A imagem deve ter até 5 MB.");
                    return;
                }

                byte[] bytes = Files.readAllBytes(
                        arquivo.toPath());

                Image novaImagem = new Image(
                        new ByteArrayInputStream(bytes));

                if (novaImagem.isError()) {

                    mensagem("Imagem inválida.");
                    return;
                }

                imagem = bytes;

                imgCapa.setImage(novaImagem);

            } catch (IOException e) {

                mensagem("Erro ao carregar imagem.");
            }
        }
    }

    @FXML
    private void onSalvar() {

        if (!SessaoUsuario.podeGerenciarNoticias()) {

            mensagem("Você não possui permissão.");
            return;
        }

        String titulo = txtTitulo.getText().trim();
        String resumo = txtResumo.getText().trim();
        String texto = txtTexto.getText().trim();

        Categoria categoria = cbCategoria.getValue();

        if (titulo.isEmpty() || resumo.isEmpty()
                || texto.isEmpty() || categoria == null
                || titulo.length() > 200
                || resumo.length() > 500) {

            mensagem("Preencha corretamente os campos.");
            return;
        }

        Noticia noticia = new Noticia();

        noticia.setTitulo(titulo);
        noticia.setResumo(resumo);
        noticia.setTexto(texto);
        noticia.setImagem(imagem);

        noticia.setIdCategoria(categoria.getId());

        noticia.setIdAutor(
                SessaoUsuario.getUsuario().getId());

        noticia.setDestaque(chkDestaque.isSelected());

        try {

            if (txtId.getText().isEmpty()) {

                noticia.setStatus("RASCUNHO");

                dao.inserir(noticia);

            } else {

                noticia.setId(
                        Integer.parseInt(txtId.getText()));

                dao.atualizar(noticia);
            }

            carregarNoticias();

            onNovo();

            mensagem("Notícia salva com sucesso.");

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    @FXML
    private void onPublicar() {

        if (!SessaoUsuario.podeGerenciarNoticias()) {

            mensagem("Você não possui permissão.");
            return;
        }

        Noticia noticia = tableNoticias
                .getSelectionModel().getSelectedItem();

        if (noticia == null) {

            mensagem("Selecione uma notícia salva.");
            return;
        }

        try {

            dao.publicar(noticia.getId());

            carregarNoticias();

            onNovo();

            mensagem("Notícia publicada com sucesso.");

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    @FXML
    private void onArquivar() {

        if (!SessaoUsuario.podeGerenciarNoticias()) {

            mensagem("Você não possui permissão.");
            return;
        }

        Noticia noticia = tableNoticias
                .getSelectionModel().getSelectedItem();

        if (noticia == null) {

            mensagem("Selecione uma notícia.");
            return;
        }

        try {

            dao.arquivar(noticia.getId());

            carregarNoticias();

            onNovo();

            mensagem("Notícia arquivada.");

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    private void carregarCategorias() {

        try {

            cbCategoria.setItems(
                    FXCollections.observableArrayList(
                            categoriaDAO.listar()));

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    private void carregarNoticias() {

        try {

            dados.setAll(dao.listar());

        } catch (SQLException e) {

            mensagem(e.getMessage());
        }
    }

    private void preencherFormulario(Noticia noticia) {

        if (noticia == null) {

            return;
        }

        txtId.setText(String.valueOf(noticia.getId()));

        txtTitulo.setText(noticia.getTitulo());
        txtResumo.setText(noticia.getResumo());
        txtTexto.setText(noticia.getTexto());

        chkDestaque.setSelected(noticia.isDestaque());

        cbCategoria.setValue(null);

        for (Categoria categoria : cbCategoria.getItems()) {

            if (categoria.getId() ==
                    noticia.getIdCategoria()) {

                cbCategoria.setValue(categoria);
                break;
            }
        }

        imagem = noticia.getImagem();

        if (imagem != null) {

            imgCapa.setImage(new Image(
                    new ByteArrayInputStream(imagem)));

        } else {

            imgCapa.setImage(null);
        }
    }

    private void mensagem(String texto) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Notícias");
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}
