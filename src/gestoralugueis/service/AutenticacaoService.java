package gestoralugueis.service;

import gestoralugueis.exception.AutenticacaoException;
import gestoralugueis.exception.RegraNegocioException;
import gestoralugueis.model.Usuario;
import gestoralugueis.model.enums.PerfilUsuario;
import gestoralugueis.repository.UsuarioRepository;
import gestoralugueis.security.CriptografiaSenha;
import gestoralugueis.validation.ValidadorUtil;
import java.util.Objects;

/**
 * Serviço responsável pelo cadastro e autenticação de usuários (SRP / DIP).
 */
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;
    private final CriptografiaSenha criptografiaSenha;

    public AutenticacaoService(UsuarioRepository usuarioRepository, CriptografiaSenha criptografiaSenha) {
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository);
        this.criptografiaSenha = Objects.requireNonNull(criptografiaSenha);
    }

    public Usuario cadastrarUsuario(String nome, String login, String senhaTextoPlano, PerfilUsuario perfil) {
        ValidadorUtil.exigirTextoObrigatorio(nome, "Nome");
        ValidadorUtil.exigirTextoObrigatorio(login, "Login");
        ValidadorUtil.exigirTextoObrigatorio(senhaTextoPlano, "Senha");
        Objects.requireNonNull(perfil, "Perfil é obrigatório.");

        String loginNormalizado = login.trim();
        if (usuarioRepository.buscarPorLogin(loginNormalizado).isPresent()) {
            throw new RegraNegocioException("Já existe usuário cadastrado com o login: " + loginNormalizado);
        }

        String senhaHash = criptografiaSenha.gerarHash(senhaTextoPlano);
        Usuario usuario = new Usuario(0, nome.trim(), loginNormalizado, senhaHash, perfil);
        return usuarioRepository.salvar(usuario);
    }

    public Usuario autenticar(String login, String senhaTextoPlano) {
        if (login == null || login.isBlank() || senhaTextoPlano == null || senhaTextoPlano.isBlank()) {
            throw new AutenticacaoException("Login e senha são obrigatórios.");
        }
        Usuario usuario = usuarioRepository.buscarPorLogin(login.trim())
                .orElseThrow(() -> new AutenticacaoException("Usuário ou senha inválidos."));

        if (!criptografiaSenha.verificar(senhaTextoPlano, usuario.getSenhaHash())) {
            throw new AutenticacaoException("Usuário ou senha inválidos.");
        }
        return usuario;
    }
}
