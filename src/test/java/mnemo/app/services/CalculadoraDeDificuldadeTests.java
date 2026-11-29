package mnemo.app.services;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class CalculadoraDeDificuldadeTests {

    @Test
    @DisplayName("Avaliação e dificuldade extremas mantém a dificuldade entre 0 e 1.")
    public void calculadoraDeDificuldadeCase1() {
        double atual = 0.9;
        double avaliacao = 1.0;

        double resultado = CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao);

        assertTrue(resultado >= 0.0 && resultado <= 1.0,
                "Dificuldade fora do intervalo: " + resultado);
    }

    @Test
    @DisplayName("Uma avaliação maior que a dificuldade atual aumenta a dificuldade.")
    public void calculadoraDeDificuldadeCase2() {
        double atual = 0.3;
        double avaliacao = 0.4;

        double resultado = CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao);

        assertTrue(resultado > atual,
                "Dificuldade diminuiu quando a avaliação foi maior que ela.");
    }

    @Test
    @DisplayName("Uma avaliação menor que a dificuldade atual diminui a dificuldade.")
    public void calculadoraDeDificuldadeCase3() {
        double atual = 0.7;
        double avaliacao = 0.6;

        double resultado = CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao);

        assertTrue(resultado < atual,
                "Dificuldade aumentou quando a avaliação foi maior que ela.");
    }

    @Test
    @DisplayName("Avaliação acima do intervalo de 0.0 e 0.1")
    public void calculadoraDeDificuldadeCase4() {
        double atual = 0.5;
        double avaliacao = 1.1;

        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao));
    }

    @Test
    @DisplayName("Avaliação abaixo do intervalo de 0.0 e 0.1")
    public void calculadoraDeDificuldadeCase5() {
        double atual = 0.5;
        double avaliacao = -0.3;

        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao));
    }

    @Test
    @DisplayName("Dificuldade acima do intervalo de 0.0 e 0.1")
    public void calculadoraDeDificuldadeCase6() {
        double atual = 1.3;
        double avaliacao = 0.5;

        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao));
    }

    @Test
    @DisplayName("Dificuldade abaixo do intervalo de 0.0 e 0.1")
    public void calculadoraDeDificuldadeCase7() {
        double atual = -0.3;
        double avaliacao = 0.5;

        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao));
    }

    @Test
    @DisplayName("Se a avaliação for igual a dificuldade, então a dificuldade não muda.")
    public void calculadoraDeDificuldadeCase8() {
        double atual = 0.5;
        double avaliacao = 0.5;

        double resultado = CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao);

        assertEquals(atual, resultado);
    }

    @Test
    @DisplayName("Parâmetro 'double atual' for NaN lança exceção IllegalArgumentException")
    public void calculadoraDeDificuldadeCase9() {
        double atual = Double.NaN;
        double avaliacao = 0.5;

        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao));
    }

    @Test
    @DisplayName("Parâmetro 'double avaliacao' for NaN lança exceção IllegalArgumentException")
    public void calculadoraDeDificuldadeCase10() {
        double atual = 0.5;
        double avaliacao = Double.NaN;

        assertThrows(IllegalArgumentException.class,
                () -> CalculadoraDeDificuldade.novaDificuldade(atual, avaliacao));
    }
}
