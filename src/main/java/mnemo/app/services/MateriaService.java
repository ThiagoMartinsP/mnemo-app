package mnemo.app.services;

import jakarta.transaction.Transactional;
import mnemo.app.dto.MateriaRequest;
import mnemo.app.dto.MateriaResponse;
import mnemo.app.entities.Materia;
import mnemo.app.repository.MateriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class MateriaService {
    private final MateriaRepository repository;

    public MateriaService(MateriaRepository repository) {
        this.repository = repository;
    }

    private Materia buscarMateria(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Não existe matéria id " + id));
    }

    @Transactional
    public MateriaResponse criar(MateriaRequest req) {
        Materia m = repository.save(new Materia(req.nome(), req.dataProva()));

        return MateriaResponse.from(m);
    }

    public List<MateriaResponse> buscarTodos() {
        List<Materia> materias = repository.findAll();

        return materias.stream()
                .map(MateriaResponse::from)
                .toList();
    }

    public MateriaResponse buscarPorId(Long id) {
        Materia m = this.buscarMateria(id);
        return MateriaResponse.from(m);
    }

    @Transactional
    public MateriaResponse editar(MateriaRequest materia, Long id) {
        Materia m = this.buscarMateria(id);

        m.setNome(materia.nome());
        m.setDataProva(materia.dataProva());

        return MateriaResponse.from(m);
    }
}
