package mnemo.app.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record SessaoRequest(@NotNull @PastOrPresent LocalDate dia,
                            @DecimalMin("0.0") @DecimalMax("1.0") double avaliacao,
                            LocalTime duracao,
                            @NotNull Long topicoId) {
}
