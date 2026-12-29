package mnemo.app.dto;

import mnemo.app.entities.Sessao;

import java.time.LocalDate;
import java.time.LocalTime;

public record SessaoResponse(Long id,
                             LocalDate dia,
                             double avaliacao,
                             LocalTime duracao,
                             String nomeTopico,
                             Long topicoId) {

    public static SessaoResponse from(Sessao s) {
        return new SessaoResponse(s.getId(),
                s.getDia(),
                s.getAvaliacao(),
                s.getDuracao(),
                s.getTopico().getNome(),
                s.getTopico().getId());
    }
}
