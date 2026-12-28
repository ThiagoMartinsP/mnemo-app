package mnemo.app.controller;

import mnemo.app.entities.Usuario;
import mnemo.app.services.UsuarioService;
import org.apache.coyote.BadRequestException;
import org.apache.http.HttpException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Usuario> getAll() {
        return this.service.listAllUsers();
    }

    @GetMapping("/{id}")
    public Usuario getById(@PathVariable Long id) {
        try {
            return this.service.listById(id);
        } catch (Exception e) {
            throw new NoSuchElementException(e);
        }
    }
}
