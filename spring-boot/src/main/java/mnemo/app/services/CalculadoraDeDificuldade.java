package mnemo.app.services;

public final class CalculadoraDeDificuldade {
    private static final double ALFA = 0.12;

    public static double novaDificuldade(double atual, double avaliacao) {
        if (Double.isNaN(atual)) {
            throw new IllegalArgumentException("Parâmetro 'double atual' é NaN (Not a Number).");
        }

        if (Double.isNaN(avaliacao)) {
            throw new IllegalArgumentException("Parâmetro 'double avaliacao' é NaN (Not a Number).");
        }

        if (atual > 1.0 || atual < 0.0) {
            throw new IllegalArgumentException("A dificuldade deve ser um valor entre 0.0 e 1.0.");
        }

        if (avaliacao > 1.0 || avaliacao < 0.0) {
            throw new IllegalArgumentException("A avaliação deve ser um valor entre 0.0 e 1.0.");
        }

        return (1 - ALFA)*atual + ALFA*avaliacao;
    }
}
