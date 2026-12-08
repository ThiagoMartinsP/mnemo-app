package mnemo.app.controller;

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
    public Sessao create(@RequestBody Sessao sessao) {
        try {
            return service.criar(sessao.getDia(),
                    sessao.getAvaliacao(),
                    sessao.getDuracao(),
                    sessao.getTopico().getId());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    e.getMessage());

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }

    @GetMapping
    public List<Sessao> getAll() {
        return service.listarTodas();
    }

    @PutMapping("/{id}")
    public Sessao editar(@RequestBody Sessao sessao,
                         @PathVariable Long id) {
        try {
           return service.editar(sessao, id);

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }
}
