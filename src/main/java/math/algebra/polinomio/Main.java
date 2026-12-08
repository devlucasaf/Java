package math.algebra.polinomio;

import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        System.out.println("--- Leitura e formatação ---");
        Polinomio p = Polinomio.interpretar("3x^3 - 2x + 5");
        Polinomio q = Polinomio.interpretar("x^2 - 1");
        Polinomio r = Polinomio.interpretar("-x^4 + 0.5x^2 - 2*x + x - 7 + 3");
        System.out.println("p(x) = " + p + " | grau " + p.grau());
        System.out.println("q(x) = " + q + " | grau " + q.grau());
        System.out.println("r(x) = " + r + " (termos semelhantes combinados)");

        System.out.println("\n--- Operações ---");
        System.out.println("p + q = " + p.somar(q));
        System.out.println("p - q = " + p.subtrair(q));
        System.out.println("p * q = " + p.multiplicar(q));
        ResultadoDivisao divisao = p.dividir(q);
        System.out.println("p / q = " + divisao.quociente() + " | resto: " + divisao.resto());
        Polinomio reconstruido = divisao.quociente().multiplicar(q).somar(divisao.resto());
        System.out.println("quociente * q + resto == p? " + reconstruido.equals(p));

        System.out.println("\n--- Avaliação (Horner), derivada e integral ---");
        System.out.println("p(2) = " + formatar(p.avaliar(2)) + " | p(-1.5) = " + formatar(p.avaliar(-1.5)));
        System.out.println("p'(x) = " + p.derivada());
        System.out.println("p''(x) = " + p.derivada().derivada());
        System.out.println("∫p dx = " + p.integral() + " + C");
        System.out.println("∫ de 0 a 2 de p(x) dx = " + formatar(p.integral(0, 2)));
        System.out.println("(∫p dx)' == p? " + p.integral().derivada().equals(p));

        System.out.println("\n--- MDC (algoritmo de Euclides) ---");
        Polinomio a = Polinomio.interpretar("x^3 - 6x^2 + 11x - 6");
        Polinomio b = Polinomio.interpretar("x^2 - 5x + 6");
        System.out.println("mdc(" + a + ", " + b + ") = " + Polinomio.mdc(a, b));
        Polinomio c = Polinomio.interpretar("x^4 - 1");
        Polinomio d = Polinomio.interpretar("x^3 + x^2 + x + 1");
        System.out.println("mdc(" + c + ", " + d + ") = " + Polinomio.mdc(c, d));

        System.out.println("\n--- Raízes reais (Durand-Kerner + polimento por Newton) ---");
        String[] exemplos = {
            "x^3 - 6x^2 + 11x - 6",
            "x^2 + 1",
            "x^4 - 5x^2 + 4",
            "2x^2 - 3x - 1",
            "x^3 - 2x^2 + x",
            "x^5 - x",
            "3x^3 - 2x + 5"
        };

        for (String texto : exemplos) {
            Polinomio polinomio = Polinomio.interpretar(texto);
            List<Double> raizes = polinomio.raizes();
            StringBuilder sb = new StringBuilder();
            for (double raiz : raizes) {
                sb.append(sb.isEmpty() ? "" : ", ").append(formatar(raiz));
            }
            System.out.printf("%-22s -> [%s]%n", polinomio, sb);
        }

        System.out.println("\n--- Igualdade com tolerância ---");
        Polinomio e1 = Polinomio.de(1, 2, 3);
        Polinomio e2 = Polinomio.de(1 + 1e-12, 2, 3 - 1e-12);
        System.out.println(e1 + " == " + e2 + "? " + e1.equals(e2));
        System.out.println(e1 + " == " + Polinomio.de(1, 2, 3.001) + "? " + e1.equals(Polinomio.de(1, 2, 3.001)));

        System.out.println("\n--- Tratamento de erros ---");
        for (String invalido : new String[] {"3x^ + 2", "2y + 1", "x^-2", ""}) {
            try {
                Polinomio.interpretar(invalido);
            } catch (IllegalArgumentException ex) {
                System.out.println("\"" + invalido + "\": " + ex.getMessage());
            }
        }

        try {
            p.dividir(Polinomio.ZERO);
        } catch (IllegalArgumentException ex) {
            System.out.println("p / 0: " + ex.getMessage());
        }
    }

    private static String formatar(double v) {
        if (v == Math.rint(v)) {
            return Long.toString((long) v);
        }

        return String.format(Locale.ROOT, "%.6f", v);
    }
}
