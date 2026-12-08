package mnemo.app.controller;

import mnemo.app.entities.Topico;
import mnemo.app.services.TopicoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/topico")
public class TopicoController {
    private final TopicoService service;

    public TopicoController(TopicoService service) {
        this.service = service;
    }

    @PostMapping
    public Topico create(@RequestBody Topico topico) {
        return service.criar(topico);
    }

    @GetMapping
    public List<Topico> getAll() {
        return service.listar();
    }

    @PutMapping("/{id}")
    public Topico update(@RequestBody Topico topico,
                         @PathVariable Long id) {
        try {
            return service.editar(topico, id);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());

        }
    }
}
