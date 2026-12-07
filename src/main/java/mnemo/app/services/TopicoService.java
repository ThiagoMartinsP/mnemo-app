package mnemo.app.services;

import jakarta.transaction.Transactional;
import mnemo.app.entities.Topico;
import mnemo.app.repository.MateriaRepository;
import mnemo.app.repository.TopicoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class TopicoService {
    private final TopicoRepository topicoRepository;
    private final MateriaRepository materiaRepository;

    public TopicoService(TopicoRepository topicoRepository,
                         MateriaRepository materiaRepository) {
        this.topicoRepository = topicoRepository;
        this.materiaRepository = materiaRepository;
    }

    @Transactional
    public Topico criar(Topico topico) { return topicoRepository.save(topico); }

    public List<Topico> listar() { return topicoRepository.findAll(); }

    public Optional<Topico> buscarPorId(Long id) { return topicoRepository.findById(id); }

    @Transactional
    public Topico editar(Topico topico, Long id) {
        Optional<Topico> topicoBuscado = this.buscarPorId(id);
        if (topicoBuscado.isPresent()) {
            Topico t = topicoBuscado.get();

            if (materiaRepository.findById(topico.getMateria().getId()).isEmpty()) {
                throw new IllegalArgumentException("A matéria de id "
                                + topico.getMateria().getId() + " não existe.");
            }

            t.setNome(topico.getNome());
            t.setMateria(topico.getMateria());
            t.setDificuldade(topico.getDificuldade());
            t.setNivel(topico.getNivel());
            t.setUltimaVezVisto(topico.getUltimaVezVisto());

            return topicoRepository.save(t);
        }

        throw new NoSuchElementException("Não existe tópico com id " + id);
    }
}
