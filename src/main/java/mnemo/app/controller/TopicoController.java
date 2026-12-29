package mnemo.app.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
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
    public TopicoResponse create(@Valid @RequestBody TopicoRequest topico) {
        return service.criar(topico);
    }

    @GetMapping
    public List<TopicoResponse> getAll() {
        return service.buscarTodos();
    }

    @GetMapping("/{id}")
    public TopicoResponse getById(@PathVariable @Positive Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public TopicoResponse update(@Valid @RequestBody TopicoRequest req,
                         @PathVariable @Positive Long id) {
        try {
            return service.editar(req, id);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }
}
