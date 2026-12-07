package mnemo.app.services;

import jakarta.transaction.Transactional;
import mnemo.app.entities.Materia;
import mnemo.app.repository.MateriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class MateriaService {
    private final MateriaRepository repository;

    public MateriaService(MateriaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Materia criar(Materia materia) {
        return repository.save(materia);
    }

    public List<Materia> listar() {
        return repository.findAll();
    }

    public Optional<Materia> buscarPorId(Long id) { return repository.findById(id); }

    @Transactional
    public Materia editar(Materia materia, Long id) {
        Optional<Materia> materiaBuscada = this.buscarPorId(id);

        if (materiaBuscada.isPresent()) {
            Materia m = materiaBuscada.get();

            m.setNome(materia.getNome());
            m.setDataProva(materia.getDataProva());

            return repository.save(m);
        }

        throw new NoSuchElementException("Não existe matéria com id " + id);
    }
}
