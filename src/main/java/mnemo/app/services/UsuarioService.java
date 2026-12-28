package mnemo.app.services;

import mnemo.app.entities.Usuario;
import mnemo.app.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) { this.repository = repository; }

    public Usuario register(Usuario usuario) {
        return repository.save(usuario);
    }

    public List<Usuario> listAllUsers() {
        return repository.findAll();
    }
}
