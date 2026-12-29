package mnemo.app.controller;

import mnemo.app.dto.TopicoRequest;
import mnemo.app.dto.TopicoResponse;
import mnemo.app.services.TopicoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/topico")
public class TopicoController {
    private final TopicoService service;

    public TopicoController(TopicoService service) {
        this.service = service;
    }

    @PostMapping
    public TopicoResponse create(@RequestBody TopicoRequest topico) {
        return service.criar(topico);
    }

    @GetMapping
    public List<TopicoResponse> getAll() {
        return service.buscarTodos();
    }

    @GetMapping("/{id}")
    public TopicoResponse getById(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public TopicoResponse update(@RequestBody TopicoRequest req,
                         @PathVariable Long id) {
        try {
            return service.editar(req, id);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }
}
