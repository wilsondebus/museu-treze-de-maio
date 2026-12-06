package br.ufn.museu.controller;

import br.ufn.museu.dao.CategoriaDAO;
import br.ufn.museu.model.Categoria;
import br.ufn.museu.util.SessaoUsuario;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

import java.sql.SQLException;

public class CategoriaController {

    @FXML
    private TextField txtId;

    @FXML
    private TextField txtNome;

    @FXML
    private TableView<Categoria> tableCategorias;

    @FXML
    private TableColumn<Categoria, Integer> colId;

    @FXML
    private TableColumn<Categoria, String> colNome;

    private final CategoriaDAO dao = new CategoriaDAO();

    private final ObservableList<Categoria> dados =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colId.setCellValueFactory(c ->
                new SimpleIntegerProperty(
                        c.getValue().getId()).asObject());

        colNome.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getNome()));

        tableCategorias.setItems(dados);

        tableCategorias.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, antigo, selecionado) ->
                        preencherFormulario(selecionado));

        carregarCategorias();
    }

    @FXML
    private void onNovo() {

        tableCategorias.getSelectionModel().clearSelection();

        txtId.clear();
        txtNome.clear();
        txtNome.requestFocus();
    }

    @FXML
    private void onSalvar() {

        if (!SessaoUsuario.isAdministrador()) {

            mensagem("Acesso negado",
                    "Somente administradores podem gerenciar categorias.");
            return;
        }

        String nome = txtNome.getText().trim();

        if (nome.isEmpty() || nome.length() > 100) {

            mensagem("Atenção",
                    "Informe um nome válido para a categoria.");
            return;
        }

        Categoria categoria = new Categoria();

        categoria.setNome(nome);

        try {

            if (txtId.getText().isEmpty()) {

                dao.inserir(categoria);

            } else {

                categoria.setId(
                        Integer.parseInt(txtId.getText()));

                dao.atualizar(categoria);
            }

            carregarCategorias();

            onNovo();

            mensagem("Sucesso",
                    "Categoria salva com sucesso.");

        } catch (SQLException e) {

            mensagem("Erro", e.getMessage());
        }
    }

    @FXML
    private void onExcluir() {

        if (!SessaoUsuario.isAdministrador()) {

            mensagem("Acesso negado",
                    "Você não possui permissão.");
            return;
        }

        if (txtId.getText().isEmpty()) {

            mensagem("Atenção",
                    "Selecione uma categoria.");
            return;
        }

        Alert confirmacao = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmação");
        confirmacao.setHeaderText("Excluir categoria?");
        confirmacao.setContentText(
                "Deseja realmente excluir esta categoria?");

        if (confirmacao.showAndWait()
                .orElse(ButtonType.CANCEL) != ButtonType.OK) {

            return;
        }

        try {

            dao.excluir(Integer.parseInt(txtId.getText()));

            carregarCategorias();
            onNovo();

            mensagem("Sucesso",
                    "Categoria excluída com sucesso.");

        } catch (SQLException e) {

            mensagem("Erro",
                    "Não foi possível excluir a categoria. "
                            + "Verifique se existem notícias vinculadas.");
        }
    }

    private void carregarCategorias() {

        try {

            dados.setAll(dao.listar());

        } catch (SQLException e) {

            mensagem("Erro", e.getMessage());
        }
    }

    private void preencherFormulario(Categoria categoria) {

        if (categoria == null) {

            txtId.clear();
            txtNome.clear();

        } else {

            txtId.setText(
                    String.valueOf(categoria.getId()));

            txtNome.setText(categoria.getNome());
        }
    }

    private void mensagem(String titulo, String texto) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}