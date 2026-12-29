package mnemo.app.dto;

import mnemo.app.entities.Materia;
import mnemo.app.entities.Topico;

public record TopicoRequest(String nome,
                            Long materiaId) {
}
