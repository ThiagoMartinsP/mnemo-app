package mnemo.app.controller;

import mnemo.app.entities.Usuario;
import mnemo.app.services.UsuarioService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @PostMapping("/register")
    public Usuario register(@RequestBody Usuario usuario) {
        return service.register(usuario);
    }


}
