package mnemo.app.dto;

import java.time.LocalDate;

public record MateriaRequest(String nome,
                             LocalDate dataProva) {
}
