package br.ufn.museu.util;

import br.ufn.museu.model.Usuario;

public class SessaoUsuario {

    private static Usuario usuario;

    public static Usuario getUsuario() {

        return usuario;
    }

    public static void setUsuario(Usuario usuarioLogado) {

        usuario = usuarioLogado;
    }

    public static void encerrar() {

        usuario = null;
    }

    public static boolean isAdministrador() {

        return usuario != null
                && usuario.isAtivo()
                && "ADMINISTRADOR".equals(usuario.getPerfil());
    }

    public static boolean isEditor() {

        return usuario != null
                && usuario.isAtivo()
                && "EDITOR".equals(usuario.getPerfil());
    }

    public static boolean podeGerenciarNoticias() {

        return isAdministrador() || isEditor();
    }
}