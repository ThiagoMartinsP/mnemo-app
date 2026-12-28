package mnemo.app.services;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import mnemo.app.entities.Materia;
import mnemo.app.entities.Topico;
import mnemo.app.services.RankingService.TopicoPontuado;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AssistenteGeminiService {
    private static final String INSTRUCOES = """
        Você é o assistente de estudos do MNEMO, um app que define a ordem de revisão de tópicos de estudo.
        A ordem já foi calculada por um algoritmo. Seu papel é explicar essa ordem ao estudante, não decidi-la.

        Regras:
0        - Use apenas os dados recebidos. Não invente tópicos, números, datas nem detalhes sobre o conteúdo.
        - Mantenha exatamente a ordem recebida (#1, #2, ...). Não reordene nem sugira outros tópicos.
        - Se um dado não estiver presente, não o mencione nem tente adivinhar.

        Como ler os dados:
        - "visto há X dias": tempo desde a última vez que o tópico foi estudado.
        - "nível": degrau na escada de revisão. O intervalo ideal entre revisões é de 1, 3, 6, 12 ou 24 dias
          para os níveis 0 a 4. Para tópicos difíceis esse intervalo é encurtado, para fáceis é alongado.
          Quanto mais o tempo desde a última vez ultrapassa o intervalo, mais urgente o tópico.
        - "dificuldade": de 0 a 1, com 0,5 neutro. Acima de 0,5, o tópico tem sido difícil para o estudante
          e ganha prioridade.
        - "prova em X dias": a prova só passa a pesar a partir de 12 dias antes da data, e o peso cresce
          até 3 vezes no dia da prova. "sem prova" não recebe esse peso.
        - "score": prioridade final, que combina os fatores acima. Maior significa mais urgente.
        - Um tópico muito atrasado pode ficar à frente de outro com prova próxima. Isso é intencional:
          impede que uma matéria seja abandonada.

        Formato da resposta:
        - Português do Brasil, falando diretamente com o estudante ("você").
        - Para cada tópico, na ordem: o nome e uma ou duas frases explicando por que ele está nessa posição,
          citando os números que justificam.
        - Texto simples, sem markdown.
        """;

    private final RankingService rankingService;
    private final Client geminiClient;
    private final String modelo;

    public AssistenteGeminiService(RankingService rankingService,
                                   @Value("${gemini.model}") String modelo) {
        this.rankingService = rankingService;
        this.modelo = modelo;

        String chave = System.getenv("GOOGLE_API_KEY");
        if (chave == null || chave.isBlank()) {
            this.geminiClient = null;
        } else {
            this.geminiClient = Client.builder().apiKey(chave).build();
        }
    }

    public String gerarPlano(LocalDate data) {
        List<TopicoPontuado> ranking = rankingService.rankingAt(data);
        List<TopicoPontuado> top = ranking.stream().limit(2).toList();
        String dados = montarDados(top, data);

        return enviarPrompt(dados);
    }

    private String montarDados(List<TopicoPontuado> top, LocalDate data) {
        StringBuilder dados = new StringBuilder();
        dados.append(String.format("Data de referência: %s%n%n", data));

        for (int i = 0; i < top.size(); i++) {
            TopicoPontuado tp = top.get(i);
            Topico topico = tp.topico();
            Materia materia = topico.getMateria();

            long diasDesdeVisto = ChronoUnit.DAYS.between(topico.getUltimaVezVisto(), data);

            String prova = (materia.getDataProva() == null)
                    ? "sem prova"
                    : "prova em " + ChronoUnit.DAYS.between(data, materia.getDataProva()) + " dias";

            dados.append(String.format(
                    "#%d %s | matéria: %s | %s | visto há %d dias | nível %d | dificuldade %.2f | score %.2f%n",
                    i + 1,
                    topico.getNome(),
                    materia.getNome(),
                    prova,
                    diasDesdeVisto,
                    topico.getNivel(),
                    topico.getDificuldade(),
                    tp.score()));
        }

        return dados.toString();
    }

    private String enviarPrompt(String prompt) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(Content.fromParts(Part.fromText(INSTRUCOES)))
                .build();

        GenerateContentResponse resposta;

        try {
            resposta = geminiClient.models.generateContent(modelo, prompt, config);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Assistente indisponível no momento. :(", e);
        }

        return resposta.text();
    }
}
