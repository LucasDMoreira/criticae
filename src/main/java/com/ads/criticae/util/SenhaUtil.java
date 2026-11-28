package com.ads.criticae.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Geração e conferência de hash de senha com PBKDF2 (já incluso no Java).
 * Formato guardado no banco:  iteracoes:salt:hash  (salt e hash em Base64).
 *
 * - SALT: valor aleatório por senha; duas pessoas com a mesma senha têm hashes diferentes.
 * - ITERAÇÕES: deixam o cálculo propositalmente lento, dificultando ataques de força bruta.
 */
public final class SenhaUtil {

    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_SALT = 16;   // bytes
    private static final int TAMANHO_HASH = 256;  // bits
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private SenhaUtil() {} // classe utilitária: não se instancia

    /** Transforma a senha em texto no hash que vai para o banco. */
    public static String gerarHash(String senha) {
        byte[] salt = new byte[TAMANHO_SALT];
        ALEATORIO.nextBytes(salt);
        byte[] hash = calcular(senha, salt, ITERACOES);
        return ITERACOES + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /** Confere se a senha digitada corresponde ao hash guardado. */
    public static boolean conferir(String senha, String armazenado) {
        if (senha == null || armazenado == null) return false;
        String[] partes = armazenado.split(":");
        if (partes.length != 3) return false;

        int iteracoes = Integer.parseInt(partes[0]);
        byte[] salt = Base64.getDecoder().decode(partes[1]);
        byte[] esperado = Base64.getDecoder().decode(partes[2]);
        byte[] calculado = calcular(senha, salt, iteracoes);

        // Comparação em tempo constante (não revela em qual byte diferiu)
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] calcular(String senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, TAMANHO_HASH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Erro ao calcular o hash da senha", e);
        }
    }
}