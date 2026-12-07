CREATE DATABASE IF NOT EXISTS museu_db;

USE museu_db;

-- Tabela de usuários
CREATE TABLE usuario (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         nome VARCHAR(100) NOT NULL,
                         email VARCHAR(150) NOT NULL UNIQUE,
                         senha VARCHAR(255) NOT NULL,
                         perfil VARCHAR(20) NOT NULL,
                         ativo BOOLEAN NOT NULL DEFAULT TRUE,

                         CHECK (perfil IN ('ADMINISTRADOR', 'EDITOR', 'LEITOR'))
);

-- Tabela de categorias
CREATE TABLE categoria (
                           id INT PRIMARY KEY AUTO_INCREMENT,
                           nome VARCHAR(100) NOT NULL UNIQUE
);

-- Tabela de notícias
CREATE TABLE noticia (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         titulo VARCHAR(200) NOT NULL,
                         resumo VARCHAR(500) NOT NULL,
                         texto TEXT NOT NULL,
                         imagem LONGBLOB,
                         id_categoria INT NOT NULL,
                         id_autor INT NOT NULL,
                         data_publicacao DATETIME,
                         status VARCHAR(20) NOT NULL DEFAULT 'RASCUNHO',
                         destaque BOOLEAN NOT NULL DEFAULT FALSE,

                         FOREIGN KEY (id_categoria) REFERENCES categoria(id),
                         FOREIGN KEY (id_autor) REFERENCES usuario(id),

                         CHECK (status IN ('RASCUNHO', 'PUBLICADA', 'ARQUIVADA'))
);