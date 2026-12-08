package mnemo.app.controller;

import mnemo.app.services.AssistenteGeminiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/assistente")
public class AssistenteController {
    private final AssistenteGeminiService service;

    public AssistenteController(AssistenteGeminiService service) {
        this.service = service;
    }

    @GetMapping(value="/plano", produces="text/plain;charset=UTF-8")
    public String getPlano(@RequestParam(required=false) LocalDate date) {
        LocalDate hoje = (date != null) ? date : LocalDate.now();
        return service.gerarPlano(hoje);
    }
}
