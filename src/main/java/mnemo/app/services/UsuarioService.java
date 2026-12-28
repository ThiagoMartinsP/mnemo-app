package mnemo.app.services;

import mnemo.app.entities.Usuario;
import mnemo.app.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) { this.repository = repository; }

    public Usuario register(Usuario usuario) {
        return repository.save(usuario);
    }

}
