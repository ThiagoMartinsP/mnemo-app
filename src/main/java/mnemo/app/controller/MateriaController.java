package mnemo.app.controller;

import mnemo.app.entities.Materia;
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
    public Materia create(@RequestBody Materia materia) {
        return service.criar(materia);
    }

    @GetMapping
    public List<Materia> getAll() {
        return service.listar();
    }

    @PutMapping("/{id}")
    public Materia update(@RequestBody Materia materia,
                          @PathVariable Long id) {
        try {
            return service.editar(materia, id);

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());

        }
    }
}
