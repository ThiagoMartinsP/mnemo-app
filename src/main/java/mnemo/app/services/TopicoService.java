package mnemo.app.services;

import jakarta.transaction.Transactional;
import mnemo.app.dto.TopicoRequest;
import mnemo.app.dto.TopicoResponse;
import mnemo.app.entities.Materia;
import mnemo.app.entities.Topico;
import mnemo.app.repository.MateriaRepository;
import mnemo.app.repository.TopicoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TopicoService {
    private final TopicoRepository topicoRepository;
    private final MateriaRepository materiaRepository;

    public TopicoService(TopicoRepository topicoRepository,
                         MateriaRepository materiaRepository) {
        this.topicoRepository = topicoRepository;
        this.materiaRepository = materiaRepository;
    }

    private Topico buscarTopico(Long id) {
        return topicoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Não existe tópico id " + id));
    }

    private Materia buscarMateria(Long id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Não existe matéria id " + id));
    }

    @Transactional
    public TopicoResponse criar(TopicoRequest req) {
        Materia materia = this.buscarMateria(req.materiaId());

        Topico topico = topicoRepository.save(new Topico(req.nome(), 0, 0.5, materia));

        return TopicoResponse.from(topico);
    }

    public List<TopicoResponse> buscarTodos() {
        List<Topico> topicos = topicoRepository.findAll();

        return topicos.stream()
                .map(TopicoResponse::from)
                .toList();
    }

    public TopicoResponse buscarPorId(Long id) {
        Topico t = this.buscarTopico(id);

        return TopicoResponse.from(t);
    }

    @Transactional
    public TopicoResponse editar(TopicoRequest req, Long id) {
        Topico t = this.buscarTopico(id);

        Materia m = this.buscarMateria(req.materiaId());

        t.setNome(req.nome());
        t.setMateria(m);

        return TopicoResponse.from(t);
    }
}
