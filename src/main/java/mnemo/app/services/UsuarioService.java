package mnemo.app.services;

import mnemo.app.entities.Usuario;
import mnemo.app.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) { this.repository = repository; }

    public List<Usuario> listAllUsers() {
        return this.repository.findAll();
    }

    public Usuario listById(Long id) {
        Optional<Usuario> user = this.repository.findById(id);

        if (user.isEmpty()) {
            throw new RuntimeException("Não existe usuário com id " + id);
        }

        return user.get();
    }
}
