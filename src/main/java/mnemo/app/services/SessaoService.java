package mnemo.app.services;

import jakarta.transaction.Transactional;
import mnemo.app.dto.SessaoRequest;
import mnemo.app.dto.SessaoResponse;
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

    private Sessao buscarSessao(Long id) {
        return sessaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Não existe sessão com id " + id));
    }

    private Topico buscarTopico(Long id) {
        return topicoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Não existe tópico com id " + id));
    }

    @Transactional
    public SessaoResponse criar(SessaoRequest req) {
        Topico t = this.buscarTopico(req.topicoId());

        t.setDificuldade(CalculadoraDeDificuldade.novaDificuldade(t.getDificuldade(), req.avaliacao()));

        Sessao sessao = sessaoRepository.save(new Sessao(req.dia(), req.avaliacao(), req.duracao(), t));

        return SessaoResponse.from(sessao);
    }

    public SessaoResponse buscarPorId(Long id) {
        Sessao s = this.buscarSessao(id);

        return SessaoResponse.from(s);
    }

    public List<SessaoResponse> buscarTodos() {
        return sessaoRepository.findAll()
                .stream()
                .map(SessaoResponse::from)
                .toList();
    }

    @Transactional
    public SessaoResponse editar(SessaoRequest req, Long id) {
        Sessao sessao = this.buscarSessao(id);
        Topico topico = this.buscarTopico(req.topicoId());

        sessao.setDia(req.dia());
        sessao.setAvaliacao(req.avaliacao());
        sessao.setDuracao(req.duracao());
        sessao.setTopico(topico);

        return SessaoResponse.from(sessao);
    }
}

