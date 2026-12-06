package br.ufn.museu.dao;

import br.ufn.museu.db.Db;
import br.ufn.museu.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void inserir(Usuario usuario) throws SQLException {

        String sql = "INSERT INTO usuario "
                + "(nome, email, senha, perfil, ativo) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getPerfil());
            stmt.setBoolean(5, usuario.isAtivo());

            stmt.executeUpdate();
        }
    }

    public void atualizar(Usuario usuario) throws SQLException {

        String sql = "UPDATE usuario SET nome = ?, email = ?, "
                + "perfil = ?, ativo = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getPerfil());
            stmt.setBoolean(4, usuario.isAtivo());
            stmt.setInt(5, usuario.getId());

            stmt.executeUpdate();
        }
    }

    public void atualizarPerfil(Usuario usuario) throws SQLException {

        String sql = "UPDATE usuario SET nome = ?, email = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setInt(3, usuario.getId());

            stmt.executeUpdate();
        }
    }

    public void atualizarSenha(int id, String senhaHash)
            throws SQLException {

        String sql = "UPDATE usuario SET senha = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, senhaHash);
            stmt.setInt(2, id);

            stmt.executeUpdate();
        }
    }

    public void alterarSituacao(int id, boolean ativo)
            throws SQLException {

        String sql = "UPDATE usuario SET ativo = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setBoolean(1, ativo);
            stmt.setInt(2, id);

            stmt.executeUpdate();
        }
    }

    public List<Usuario> listar() throws SQLException {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = "SELECT * FROM usuario ORDER BY nome";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                usuarios.add(map(rs));
            }
        }

        return usuarios;
    }

    public Usuario buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM usuario WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    public Usuario buscarPorEmail(String email) throws SQLException {

        String sql = "SELECT * FROM usuario WHERE email = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    private Usuario map(ResultSet rs) throws SQLException {

        Usuario usuario = new Usuario();

        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setEmail(rs.getString("email"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setPerfil(rs.getString("perfil"));
        usuario.setAtivo(rs.getBoolean("ativo"));

        return usuario;
    }
}