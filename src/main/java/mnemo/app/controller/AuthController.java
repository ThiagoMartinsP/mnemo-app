package mnemo.app.controller;

import mnemo.app.entities.Usuario;
import mnemo.app.services.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/register")
    public Usuario register(@RequestBody Usuario usuario) {
        return service.register(usuario);
    }

    @PostMapping("/login")
    public Long login(@RequestParam String login,
                      @RequestParam String senha) {

        return service.login(login, senha);
    }
}
