package br.ufn.museu.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class Db {

    public static Connection getConnection() throws SQLException {

        Properties propriedades = new Properties();

        try (FileInputStream arquivo =
                     new FileInputStream("config/database.properties")) {

            propriedades.load(arquivo);

        } catch (IOException e) {

            throw new SQLException(
                    "Erro ao carregar as configurações do banco.", e);
        }

        String url = propriedades.getProperty("url");
        String usuario = propriedades.getProperty("user");
        String senha = propriedades.getProperty("password");

        return DriverManager.getConnection(url, usuario, senha);
    }
}