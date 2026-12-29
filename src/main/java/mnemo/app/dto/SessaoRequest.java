package mnemo.app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SessaoRequest(LocalDate dia,
                            double avaliacao,
                            LocalTime duracao,
                            Long topicoId) {
}
