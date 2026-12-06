package br.ufn.museu.controller;

import br.ufn.museu.dao.UsuarioDAO;
import br.ufn.museu.model.Usuario;
import br.ufn.museu.util.SenhaUtil;
import br.ufn.museu.util.SessaoUsuario;

import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;

import java.sql.SQLException;

public class UsuarioController {

    @FXML
    private TextField txtId;

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtEmail;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private ComboBox<String> cbPerfil;

    @FXML
    private CheckBox chkAtivo;

    @FXML
    private TableView<Usuario> tableUsuarios;

    @FXML
    private TableColumn<Usuario, Integer> colId;

    @FXML
    private TableColumn<Usuario, String> colNome;

    @FXML
    private TableColumn<Usuario, String> colEmail;

    @FXML
    private TableColumn<Usuario, String> colPerfil;

    @FXML
    private TableColumn<Usuario, String> colAtivo;

    private final UsuarioDAO dao = new UsuarioDAO();

    private final ObservableList<Usuario> dados =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        cbPerfil.setItems(
                FXCollections.observableArrayList(
                        "ADMINISTRADOR", "EDITOR", "LEITOR"));

        colId.setCellValueFactory(c ->
                new SimpleIntegerProperty(
                        c.getValue().getId()).asObject());

        colNome.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getNome()));

        colEmail.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getEmail()));

        colPerfil.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getPerfil()));

        colAtivo.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().isAtivo()
                                ? "Ativo" : "Inativo"));

        tableUsuarios.setItems(dados);

        tableUsuarios.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, antigo, selecionado) ->
                        preencherFormulario(selecionado));

        if (SessaoUsuario.isAdministrador()) {

            carregarUsuarios();
        }

        onNovo();
    }

    @FXML
    private void onNovo() {

        tableUsuarios.getSelectionModel().clearSelection();

        txtId.clear();
        txtNome.clear();
        txtEmail.clear();
        txtSenha.clear();

        cbPerfil.setValue("LEITOR");

        chkAtivo.setSelected(true);

        txtSenha.setDisable(false);
    }

    @FXML
    private void onSalvar() {

        if (!SessaoUsuario.isAdministrador()) {

            mensagem("Acesso negado",
                    "Você não possui permissão.");
            return;
        }

        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();
        String senha = txtSenha.getText();
        String perfil = cbPerfil.getValue();

        boolean novo = txtId.getText().isEmpty();

        if (nome.isEmpty() || email.isEmpty()
                || perfil == null) {

            mensagem("Atenção",
                    "Preencha todos os campos obrigatórios.");
            return;
        }

        if (!email.contains("@")) {

            mensagem("Atenção", "Informe um e-mail válido.");
            return;
        }

        if (novo && senha.length() < 8) {

            mensagem("Atenção",
                    "A senha deve possuir pelo menos 8 caracteres.");
            return;
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setPerfil(perfil);
        usuario.setAtivo(chkAtivo.isSelected());

        try {

            if (novo) {

                usuario.setSenha(
                        SenhaUtil.gerarHash(senha));

                dao.inserir(usuario);

            } else {

                usuario.setId(
                        Integer.parseInt(txtId.getText()));

                if (usuario.getId() ==
                        SessaoUsuario.getUsuario().getId()
                        && (!usuario.isAtivo()
                        || !"ADMINISTRADOR".equals(perfil))) {

                    mensagem("Atenção",
                            "Você não pode desativar ou remover "
                                    + "seu próprio perfil de administrador.");
                    return;
                }

                dao.atualizar(usuario);

                if (usuario.getId() ==
                        SessaoUsuario.getUsuario().getId()) {

                    SessaoUsuario.setUsuario(
                            dao.buscarPorId(usuario.getId()));
                }
            }

            carregarUsuarios();
            onNovo();

            mensagem("Sucesso",
                    "Usuário salvo com sucesso.");

        } catch (SQLException e) {

            mensagem("Erro", e.getMessage());
        }
    }

    @FXML
    private void onAtivar() {

        alterarSituacao(true);
    }

    @FXML
    private void onDesativar() {

        alterarSituacao(false);
    }

    private void alterarSituacao(boolean ativo) {

        if (!SessaoUsuario.isAdministrador()) {

            mensagem("Acesso negado",
                    "Você não possui permissão.");
            return;
        }

        Usuario usuario = tableUsuarios
                .getSelectionModel().getSelectedItem();

        if (usuario == null) {

            mensagem("Atenção",
                    "Selecione um usuário.");
            return;
        }

        if (!ativo && usuario.getId() ==
                SessaoUsuario.getUsuario().getId()) {

            mensagem("Atenção",
                    "Você não pode desativar seu próprio usuário.");
            return;
        }

        try {

            dao.alterarSituacao(usuario.getId(), ativo);

            carregarUsuarios();
            onNovo();

            mensagem("Sucesso",
                    "Situação atualizada.");

        } catch (SQLException e) {

            mensagem("Erro", e.getMessage());
        }
    }

    private void carregarUsuarios() {

        try {

            dados.setAll(dao.listar());

        } catch (SQLException e) {

            mensagem("Erro", e.getMessage());
        }
    }

    private void preencherFormulario(Usuario usuario) {

        if (usuario == null) {

            return;
        }

        txtId.setText(
                String.valueOf(usuario.getId()));

        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail());

        cbPerfil.setValue(usuario.getPerfil());

        chkAtivo.setSelected(usuario.isAtivo());

        txtSenha.clear();
        txtSenha.setDisable(true);
    }

    private void mensagem(String titulo, String texto) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}