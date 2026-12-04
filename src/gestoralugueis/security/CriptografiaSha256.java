package gestoralugueis.security;

import gestoralugueis.exception.ValidacaoException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Implementação de criptografia unidirecional utilizando SHA-256.
 */
public class CriptografiaSha256 implements CriptografiaSenha {

    @Override
    public String gerarHash(String senhaTextoPlano) {
        if (senhaTextoPlano == null || senhaTextoPlano.isBlank()) {
            throw new ValidacaoException("A senha não pode ser vazia.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(senhaTextoPlano.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível na JVM.", e);
        }
    }

    @Override
    public boolean verificar(String senhaTextoPlano, String hashArmazenado) {
        if (senhaTextoPlano == null || hashArmazenado == null || hashArmazenado.isBlank()) {
            return false;
        }
        String hashCalculado = gerarHash(senhaTextoPlano);
        return MessageDigest.isEqual(
                hashCalculado.getBytes(StandardCharsets.UTF_8),
                hashArmazenado.getBytes(StandardCharsets.UTF_8));
    }
}
