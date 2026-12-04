package gestoralugueis.security;

/**
 * Contrato para geração e verificação de hashes de senha.
 */
public interface CriptografiaSenha {

    String gerarHash(String senhaTextoPlano);

    boolean verificar(String senhaTextoPlano, String hashArmazenado);
}
