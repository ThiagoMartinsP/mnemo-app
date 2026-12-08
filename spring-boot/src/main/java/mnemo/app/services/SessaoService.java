package mnemo.app.services;

import jakarta.transaction.Transactional;
import mnemo.app.entities.Sessao;
import mnemo.app.entities.Topico;
import mnemo.app.repository.SessaoRepository;
import mnemo.app.repository.TopicoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class SessaoService {
    private final SessaoRepository sessaoRepository;
    private final TopicoRepository topicoRepository;

    public SessaoService(SessaoRepository sessaoRepository,
                         TopicoRepository topicoRepository) {
        this.sessaoRepository = sessaoRepository;
        this.topicoRepository = topicoRepository;
    }

    public Optional<Sessao> buscarPorId(Long id) { return sessaoRepository.findById(id); }

    public List<Sessao> listarTodas() {
        return sessaoRepository.findAll();
    }

    @Transactional
    public Sessao criar(LocalDate dia,
                        double avaliacao,
                        LocalTime duracao,
                        Long topicoId) {
        Optional<Topico> t = topicoRepository.findById(topicoId);

        if (t.isPresent()) {
            Topico topico = t.get();
            topico.setDificuldade(CalculadoraDeDificuldade.novaDificuldade(topico.getDificuldade(), avaliacao));
            Sessao sessao = new Sessao(dia, avaliacao, duracao, topico);

            return sessaoRepository.save(sessao);
        }

        throw new NoSuchElementException("Tópico com id " + topicoId + " não existente.");
    }

    @Transactional
    public Sessao editar(Sessao sessao, Long id) {

        Optional<Sessao> s = this.buscarPorId(id);
        if (s.isPresent()) {
            Sessao sessaoBuscada = s.get();

            if (topicoRepository.findById(sessao.getTopico().getId()).isEmpty()) {
                throw new IllegalArgumentException("Não existe tópico com id "
                            + sessao.getTopico().getId());
            }

            sessaoBuscada.setTopico(sessao.getTopico());
            sessaoBuscada.setAvaliacao(sessao.getAvaliacao());
            sessaoBuscada.setDia(sessao.getDia());
            sessaoBuscada.setDuracao(sessao.getDuracao());

            return sessaoRepository.save(sessaoBuscada);
        }

        throw new NoSuchElementException("Não existe sessão com id " + id);
    }
}

