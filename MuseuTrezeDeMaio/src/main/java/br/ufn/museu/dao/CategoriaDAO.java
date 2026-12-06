package br.ufn.museu.dao;

import br.ufn.museu.db.Db;
import br.ufn.museu.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public void inserir(Categoria categoria) throws SQLException {

        String sql = "INSERT INTO categoria (nome) VALUES (?)";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNome());

            stmt.executeUpdate();
        }
    }

    public void atualizar(Categoria categoria) throws SQLException {

        String sql = "UPDATE categoria SET nome = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNome());
            stmt.setInt(2, categoria.getId());

            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM categoria WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }

    public List<Categoria> listar() throws SQLException {

        List<Categoria> categorias = new ArrayList<>();

        String sql = "SELECT * FROM categoria ORDER BY nome";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                categorias.add(map(rs));
            }
        }

        return categorias;
    }

    public Categoria buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM categoria WHERE id = ?";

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

    private Categoria map(ResultSet rs) throws SQLException {

        Categoria categoria = new Categoria();

        categoria.setId(rs.getInt("id"));
        categoria.setNome(rs.getString("nome"));

        return categoria;
    }
}