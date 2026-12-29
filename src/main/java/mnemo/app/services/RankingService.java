package mnemo.app.services;

import mnemo.app.dto.TopicoResponse;
import mnemo.app.repository.TopicoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class RankingService {
    private final TopicoRepository topicoRepository;

    public record TopicoPontuado(TopicoResponse topico, double score) {}

    public RankingService(TopicoRepository topicoRepository) {
        this.topicoRepository = topicoRepository;
    }

    public List<TopicoPontuado> rankingAt(LocalDate data) {
        return topicoRepository.findAll().stream()
                .map(t -> new TopicoPontuado(TopicoResponse.from(t), CalculadoraDeScore.calculate(t, data)))
                .sorted(Comparator.comparingDouble(TopicoPontuado::score).reversed())
                .toList();
    }
}
