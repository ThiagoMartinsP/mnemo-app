package mnemo.app.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record MateriaRequest(@NotBlank String nome,
                             @FutureOrPresent LocalDate dataProva) {
}
