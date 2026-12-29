package mnemo.app.dto;

import mnemo.app.entities.Materia;

import java.time.LocalDate;

public record MateriaResponse(Long id,
                              String nome,
                              LocalDate dataProva) {

    public static MateriaResponse from(Materia m) {
        return new MateriaResponse(m.getId(),
                m.getNome(),
                m.getDataProva());
    }
}
