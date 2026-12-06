package br.ufn.museu.util;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class SenhaUtil {

    private static final int ITERACOES = 600000;

    public static String gerarHash(String senha) {

        byte[] salt = new byte[16];

        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        byte[] hash = calcularHash(senha, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarSenha(String senha,
                                         String hashArmazenado) {

        if (senha == null || hashArmazenado == null) {
            return false;
        }

        try {

            String[] partes = hashArmazenado.split(":");

            if (partes.length != 2) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(partes[0]);

            byte[] hashOriginal =
                    Base64.getDecoder().decode(partes[1]);

            byte[] novoHash = calcularHash(senha, salt);

            return MessageDigest.isEqual(hashOriginal, novoHash);

        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    private static byte[] calcularHash(String senha, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                senha.toCharArray(),
                salt,
                ITERACOES,
                256
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Erro ao gerar hash da senha.", e);

        } finally {

            spec.clearPassword();
        }
    }
}