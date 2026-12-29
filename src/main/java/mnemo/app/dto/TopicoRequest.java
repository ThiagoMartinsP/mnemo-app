package mnemo.app.dto;

import jakarta.validation.constraints.*;

public record TopicoRequest(@NotBlank String nome,
                            @NotNull Long materiaId) {
}
