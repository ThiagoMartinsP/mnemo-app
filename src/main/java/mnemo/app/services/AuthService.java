package mnemo.app.services;

import mnemo.app.entities.Usuario;
import mnemo.app.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final UsuarioRepository repository;

    public AuthService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario register(Usuario usuario) {
        return this.repository.save(usuario);
    }

    public Long login(String login, String password) {
        Optional<Usuario> searchedUser = this.repository.findByLogin(login);

        if (searchedUser.isEmpty()) {
            throw new RuntimeException("Usuário com esse login não existe.");
        }

        Usuario user = searchedUser.get();

        if (user.getSenha().equals(password)) {
            return user.getId();

        } else {
            throw new RuntimeException("Senha incorreta para usuário " + login);
        }
    }
}
