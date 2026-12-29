package mnemo.app.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import mnemo.app.dto.MateriaRequest;
import mnemo.app.dto.MateriaResponse;
import mnemo.app.services.MateriaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/materia")
public class MateriaController {
    private final MateriaService service;

    public MateriaController(MateriaService service) {
        this.service = service;
    }

    @PostMapping
    public MateriaResponse create(@Valid @RequestBody MateriaRequest materia) {
        return service.criar(materia);
    }

    @GetMapping
    public List<MateriaResponse> getAll() {
        return service.buscarTodos();
    }

    @GetMapping("/{id}")
    public MateriaResponse getById(@PathVariable @Positive Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public MateriaResponse update(@Valid @RequestBody MateriaRequest materia,
                          @PathVariable @Positive Long id) {
        try {
            return service.editar(materia, id);

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }
}
