package mnemo.app.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import mnemo.app.dto.SessaoRequest;
import mnemo.app.dto.SessaoResponse;
import mnemo.app.entities.Sessao;
import mnemo.app.services.SessaoService;
import org.springframework.data.repository.core.RepositoryCreationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/sessao")
public class SessaoController {
    private final SessaoService service;

    public SessaoController(SessaoService service) {
        this.service = service;
    }

    @PostMapping
    public SessaoResponse create(@Valid @RequestBody SessaoRequest req) { return service.criar(req); }

    @GetMapping
    public List<SessaoResponse> getAll() { return service.buscarTodos(); }

    @GetMapping("/{id}")
    public SessaoResponse getById(@PathVariable @Positive Long id) { return service.buscarPorId(id); }

    @PutMapping("/{id}")
    public SessaoResponse update(@Valid @RequestBody SessaoRequest req,
                         @PathVariable @Positive Long id) {
        try {
           return service.editar(req, id);

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }
}
