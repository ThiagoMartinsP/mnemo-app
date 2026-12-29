package mnemo.app.dto;

import mnemo.app.entities.Materia;
import mnemo.app.entities.Topico;

import java.time.LocalDate;

public record TopicoResponse(Long id,
                             String nome,
                             LocalDate ultimaVezVisto,
                             int nivel,
                             double dificuldade,
                             MateriaResponse materia) {

    public static TopicoResponse from(Topico t) {
        return new TopicoResponse(t.getId(),
                t.getNome(),
                t.getUltimaVezVisto(),
                t.getNivel(),
                t.getDificuldade(),
                MateriaResponse.from(t.getMateria()));
    }
}
