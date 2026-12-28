package mnemo.app.controller;

import mnemo.app.entities.Usuario;
import mnemo.app.services.UsuarioService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @PostMapping("/register")
    public Usuario register(@RequestBody Usuario usuario) {
        return service.register(usuario);
    }

    @GetMapping("/list")
    public List<Usuario> list() {
        return service.listAllUsers();
    }
}
