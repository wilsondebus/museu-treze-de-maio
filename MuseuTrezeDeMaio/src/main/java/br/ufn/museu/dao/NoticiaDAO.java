package br.ufn.museu.dao;

import br.ufn.museu.db.Db;
import br.ufn.museu.model.Noticia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

    public void inserir(Noticia noticia) throws SQLException {

        String sql = "INSERT INTO noticia "
                + "(titulo, resumo, texto, imagem, id_categoria, "
                + "id_autor, status, destaque) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'RASCUNHO', ?)";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setBytes(4, noticia.getImagem());
            stmt.setInt(5, noticia.getIdCategoria());
            stmt.setInt(6, noticia.getIdAutor());
            stmt.setBoolean(7, noticia.isDestaque());

            stmt.executeUpdate();
        }
    }

    public void atualizar(Noticia noticia) throws SQLException {

        String sql = "UPDATE noticia SET titulo = ?, resumo = ?, "
                + "texto = ?, imagem = ?, id_categoria = ?, "
                + "destaque = ? WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, noticia.getTitulo());
            stmt.setString(2, noticia.getResumo());
            stmt.setString(3, noticia.getTexto());
            stmt.setBytes(4, noticia.getImagem());
            stmt.setInt(5, noticia.getIdCategoria());
            stmt.setBoolean(6, noticia.isDestaque());
            stmt.setInt(7, noticia.getId());

            stmt.executeUpdate();
        }
    }

    public void publicar(int id) throws SQLException {

        String sql = "UPDATE noticia SET status = 'PUBLICADA', "
                + "data_publicacao = NOW() "
                + "WHERE id = ? AND status <> 'PUBLICADA'";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }

    public void arquivar(int id) throws SQLException {

        String sql = "UPDATE noticia SET status = 'ARQUIVADA' "
                + "WHERE id = ?";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            stmt.executeUpdate();
        }
    }

    public List<Noticia> listar() throws SQLException {

        List<Noticia> noticias = new ArrayList<>();

        String sql = "SELECT * FROM noticia ORDER BY id DESC";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                noticias.add(map(rs));
            }
        }

        return noticias;
    }

    public List<Noticia> listarPublicadas() throws SQLException {

        List<Noticia> noticias = new ArrayList<>();

        String sql = "SELECT * FROM noticia "
                + "WHERE status = 'PUBLICADA' "
                + "ORDER BY destaque DESC, data_publicacao DESC";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                noticias.add(map(rs));
            }
        }

        return noticias;
    }

    public List<Noticia> buscarPorPalavraChave(String palavra)
            throws SQLException {

        List<Noticia> noticias = new ArrayList<>();

        String sql = "SELECT * FROM noticia "
                + "WHERE status = 'PUBLICADA' "
                + "AND (titulo LIKE ? OR resumo LIKE ? "
                + "OR texto LIKE ?) "
                + "ORDER BY destaque DESC, data_publicacao DESC";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, "%" + palavra + "%");
            stmt.setString(2, "%" + palavra + "%");
            stmt.setString(3, "%" + palavra + "%");

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    noticias.add(map(rs));
                }
            }
        }

        return noticias;
    }

    public List<Noticia> filtrarPorCategoria(int idCategoria)
            throws SQLException {

        List<Noticia> noticias = new ArrayList<>();

        String sql = "SELECT * FROM noticia "
                + "WHERE status = 'PUBLICADA' "
                + "AND id_categoria = ? "
                + "ORDER BY destaque DESC, data_publicacao DESC";

        try (Connection con = Db.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, idCategoria);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    noticias.add(map(rs));
                }
            }
        }

        return noticias;
    }

    public Noticia buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM noticia WHERE id = ?";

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

    private Noticia map(ResultSet rs) throws SQLException {

        Noticia noticia = new Noticia();

        noticia.setId(rs.getInt("id"));
        noticia.setTitulo(rs.getString("titulo"));
        noticia.setResumo(rs.getString("resumo"));
        noticia.setTexto(rs.getString("texto"));
        noticia.setImagem(rs.getBytes("imagem"));
        noticia.setIdCategoria(rs.getInt("id_categoria"));
        noticia.setIdAutor(rs.getInt("id_autor"));
        noticia.setStatus(rs.getString("status"));
        noticia.setDestaque(rs.getBoolean("destaque"));

        Timestamp data = rs.getTimestamp("data_publicacao");

        if (data != null) {

            noticia.setDataPublicacao(data.toLocalDateTime());
        }

        return noticia;
    }
}