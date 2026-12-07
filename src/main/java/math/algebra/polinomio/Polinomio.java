package math.algebra.polinomio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Polinomio {
    private static final double EPSILON = 1e-12;
    private static final double TOLERANCIA_IGUALDADE = 1e-9;

    public static final Polinomio ZERO = new Polinomio(new double[] {0});
    public static final Polinomio UM   = new Polinomio(new double[] {1});

    public record ResultadoDivisao(Polinomio quociente, Polinomio resto) {
    }

    // coeficientes[i] multiplica x^i
    private final double[] coeficientes;

    private Polinomio(double[] coeficientes) {
        int n = coeficientes.length;
        while (n > 1 && Math.abs(coeficientes[n - 1]) < EPSILON) {
            n--;
        }
        this.coeficientes = Arrays.copyOf(coeficientes, Math.max(n, 1));
        if (this.coeficientes.length == 1 && Math.abs(this.coeficientes[0]) < EPSILON) {
            this.coeficientes[0] = 0;
        }
    }

    public static Polinomio de(double... coeficientesCrescentes) {
        if (coeficientesCrescentes == null || coeficientesCrescentes.length == 0) {
            return ZERO;
        }

        for (double c : coeficientesCrescentes) {
            if (!Double.isFinite(c)) {
                throw new IllegalArgumentException("Coeficiente inválido: " + c);
            }
        }
        return new Polinomio(coeficientesCrescentes.clone());
    }

    public static Polinomio monomio(double coeficiente, int expoente) {
        if (expoente < 0) {
            throw new IllegalArgumentException("Expoente não pode ser negativo: " + expoente);
        }

        double[] c = new double[expoente + 1];
        c[expoente] = coeficiente;
        return new Polinomio(c);
    }

    // --- LEITURA DE TEXTO ---

    public static Polinomio interpretar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Texto do polinômio vazio");
        }

        String s = texto.replaceAll("\\s+", "").replace("*", "").toLowerCase();
        List<String> termos = new ArrayList<>();
        int inicio = 0;
        for (int i = 1; i < s.length(); i++) {
            char c = s.charAt(i);
            char anterior = s.charAt(i - 1);
            if ((c == '+' || c == '-') && anterior != '^' && anterior != 'e') {
                termos.add(s.substring(inicio, i));
                inicio = i;
            }
        }
        termos.add(s.substring(inicio));

        double[] c = new double[1];
        for (String termo : termos) {
            int[] expoente = new int[1];
            double coef = interpretarTermo(termo, texto, expoente);
            if (expoente[0] >= c.length) {
                c = Arrays.copyOf(c, expoente[0] + 1);
            }
            c[expoente[0]] += coef;
        }
        return new Polinomio(c);
    }

    private static double interpretarTermo(String termo, String original, int[] expoente) {
        if (termo.isEmpty() || termo.equals("+") || termo.equals("-")) {
            throw new IllegalArgumentException("Termo vazio em \"" + original + "\"");
        }

        int posX = termo.indexOf('x');
        String parteCoef = posX < 0 ? termo : termo.substring(0, posX);
        double coef;
        try {
            coef = switch (parteCoef) {
                case "", "+" -> 1;
                case "-" -> -1;
                default -> Double.parseDouble(parteCoef);
            };
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Coeficiente inválido \"" + parteCoef + "\" em \"" + original + "\"");
        }

        if (posX < 0) {
            expoente[0] = 0;
            return coef;
        }

        String resto = termo.substring(posX + 1);
        if (resto.isEmpty()) {
            expoente[0] = 1;
        } else if (resto.startsWith("^")) {
            String textoExpoente = resto.substring(1);
            if (textoExpoente.startsWith("-")) {
                throw new IllegalArgumentException("Expoente negativo em \"" + original + "\"");
            }
            if (!textoExpoente.matches("\\d{1,9}")) {
                throw new IllegalArgumentException("Expoente inválido \"" + textoExpoente + "\" em \"" + original + "\"");
            }

            expoente[0] = Integer.parseInt(textoExpoente);
        } else {
            throw new IllegalArgumentException("Termo inválido \"" + termo + "\" em \"" + original + "\"");
        }
        return coef;
    }

    // --- CONSULTAS ---

    public int grau() {
        return coeficientes.length - 1;
    }

    public double coeficiente(int expoente) {
        return expoente >= 0 && expoente < coeficientes.length ? coeficientes[expoente] : 0;
    }

    public double[] coeficientes() {
        return coeficientes.clone();
    }

    public double coeficienteLider() {
        return coeficientes[coeficientes.length - 1];
    }

    public boolean ehZero() {
        return coeficientes.length == 1 && coeficientes[0] == 0;
    }

    public double avaliar(double x) {
        double resultado = 0;
        for (int i = coeficientes.length - 1; i >= 0; i--) {
            resultado = resultado * x + coeficientes[i];
        }
        return resultado;
    }

    // --- OPERACOES ---

    public Polinomio somar(Polinomio outro) {
        double[] r = new double[Math.max(coeficientes.length, outro.coeficientes.length)];
        for (int i = 0; i < r.length; i++) {
            r[i] = coeficiente(i) + outro.coeficiente(i);
        }
        return new Polinomio(r);
    }

    public Polinomio subtrair(Polinomio outro) {
        return somar(outro.escalar(-1));
    }

    public Polinomio escalar(double fator) {
        double[] r = coeficientes.clone();
        for (int i = 0; i < r.length; i++) {
            r[i] *= fator;
        }
        return new Polinomio(r);
    }

    public Polinomio multiplicar(Polinomio outro) {
        double[] r = new double[coeficientes.length + outro.coeficientes.length - 1];
        for (int i = 0; i < coeficientes.length; i++) {
            for (int j = 0; j < outro.coeficientes.length; j++) {
                r[i + j] += coeficientes[i] * outro.coeficientes[j];
            }
        }
        return new Polinomio(r);
    }

    public ResultadoDivisao dividir(Polinomio divisor) {
        if (divisor.ehZero()) {
            throw new IllegalArgumentException("Divisão por polinômio nulo");
        }

        double[] resto = coeficientes.clone();
        int gd = divisor.grau();
        if (grau() < gd) {
            return new ResultadoDivisao(ZERO, this);
        }

        double[] quociente = new double[grau() - gd + 1];
        double lider = divisor.coeficienteLider();
        for (int k = grau() - gd; k >= 0; k--) {
            double q = resto[k + gd] / lider;
            quociente[k] = q;
            for (int j = 0; j <= gd; j++) {
                resto[k + j] -= q * divisor.coeficientes[j];
            }
            resto[k + gd] = 0;
        }
        double[] r = Arrays.copyOf(resto, Math.max(gd, 1));
        return new ResultadoDivisao(new Polinomio(quociente), new Polinomio(limparRuido(r, escala())));
    }

    public Polinomio derivada() {
        if (grau() == 0) {
            return ZERO;
        }

        double[] r = new double[coeficientes.length - 1];
        for (int i = 1; i < coeficientes.length; i++) {
            r[i - 1] = coeficientes[i] * i;
        }
        return new Polinomio(r);
    }

    public Polinomio integral() {
        double[] r = new double[coeficientes.length + 1];
        for (int i = 0; i < coeficientes.length; i++) {
            r[i + 1] = coeficientes[i] / (i + 1);
        }
        return new Polinomio(r);
    }

    public double integral(double a, double b) {
        Polinomio primitiva = integral();
        return primitiva.avaliar(b) - primitiva.avaliar(a);
    }

    public Polinomio monico() {
        if (ehZero()) {
            return this;
        }

        return escalar(1 / coeficienteLider());
    }

    public static Polinomio mdc(Polinomio a, Polinomio b) {
        while (!b.ehZero()) {
            Polinomio resto = a.dividir(b).resto();
            a = b;
            b = resto;
        }
        return a.monico();
    }

    // --- RAIZES ---

    public List<Double> raizes() {
        return raizes(1e-7);
    }

    public List<Double> raizes(double tolerancia) {
        if (ehZero()) {
            throw new IllegalArgumentException("Polinômio nulo possui infinitas raízes");
        }

        List<Double> reais = new ArrayList<>();
        int n = grau();
        if (n == 0) {
            return reais;
        }

        double[] c = monico().coeficientes;
        double raio = 1;
        for (int i = 0; i < n; i++) {
            raio = Math.max(raio, 1 + Math.abs(c[i]));
        }

        // Durand-Kerner: todas as raízes complexas simultaneamente
        double[] re = new double[n];
        double[] im = new double[n];
        double baseRe = 0.4;
        double baseIm = 0.9;
        double pRe = 1;
        double pIm = 0;
        for (int i = 0; i < n; i++) {
            re[i] = pRe * raio / 2;
            im[i] = pIm * raio / 2;
            double t = pRe * baseRe - pIm * baseIm;
            pIm = pRe * baseIm + pIm * baseRe;
            pRe = t;
        }

        for (int iter = 0; iter < 5000; iter++) {
            double maiorPasso = 0;
            for (int i = 0; i < n; i++) {
                double vRe = 1;
                double vIm = 0;
                for (int k = n - 1; k >= 0; k--) {
                    double t = vRe * re[i] - vIm * im[i] + c[k];
                    vIm = vRe * im[i] + vIm * re[i];
                    vRe = t;
                }
                double dRe = 1;
                double dIm = 0;
                for (int j = 0; j < n; j++) {
                    if (j == i) {
                        continue;
                    }
                    double difRe = re[i] - re[j];
                    double difIm = im[i] - im[j];
                    double t = dRe * difRe - dIm * difIm;
                    dIm = dRe * difIm + dIm * difRe;
                    dRe = t;
                }
                double den = dRe * dRe + dIm * dIm;
                if (den == 0) {
                    re[i] += 1e-6;
                    continue;
                }
                double passoRe = (vRe * dRe + vIm * dIm) / den;
                double passoIm = (vIm * dRe - vRe * dIm) / den;
                re[i] -= passoRe;
                im[i] -= passoIm;
                maiorPasso = Math.max(maiorPasso, Math.hypot(passoRe, passoIm));
            }
            if (maiorPasso < 1e-15) {
                break;
            }
        }

        Polinomio derivada = derivada();
        for (int i = 0; i < n; i++) {
            if (Math.abs(im[i]) > Math.sqrt(tolerancia) * (1 + Math.abs(re[i]))) {
                continue;
            }
            double x = polirComNewton(re[i], derivada);
            if (Math.abs(x - Math.rint(x)) < 1e-9) {
                x = Math.rint(x);
            }
            if (Math.abs(avaliar(x)) > Math.sqrt(tolerancia) * escala() * Math.max(1, Math.pow(Math.abs(x), n))) {
                continue;
            }
            boolean repetida = false;
            for (double r : reais) {
                if (Math.abs(r - x) < Math.sqrt(tolerancia) * (1 + Math.abs(x))) {
                    repetida = true;
                    break;
                }
            }
            if (!repetida) {
                reais.add(x == 0 ? 0.0 : x);
            }
        }
        reais.sort(null);
        return reais;
    }

    private double polirComNewton(double x, Polinomio derivada) {
        for (int i = 0; i < 100; i++) {
            double d = derivada.avaliar(x);
            if (d == 0) {
                break;
            }
            double passo = avaliar(x) / d;
            x -= passo;
            if (Math.abs(passo) < 1e-15 * (1 + Math.abs(x))) {
                break;
            }
        }
        return x;
    }

    private double escala() {
        double m = 0;
        for (double c : coeficientes) {
            m = Math.max(m, Math.abs(c));
        }
        return Math.max(m, 1);
    }

    private static double[] limparRuido(double[] c, double escala) {
        for (int i = 0; i < c.length; i++) {
            if (Math.abs(c[i]) < 1e-10 * escala) {
                c[i] = 0;
            }
        }
        return c;
    }

    // --- IGUALDADE E TEXTO ---

    public boolean quaseIgual(Polinomio outro, double tolerancia) {
        int n = Math.max(coeficientes.length, outro.coeficientes.length);
        for (int i = 0; i < n; i++) {
            if (Math.abs(coeficiente(i) - outro.coeficiente(i)) > tolerancia) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Polinomio outro)) {
            return false;
        }

        return quaseIgual(outro, TOLERANCIA_IGUALDADE);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(grau());
    }

    @Override
    public String toString() {
        if (ehZero()) {
            return "0";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = coeficientes.length - 1; i >= 0; i--) {
            double c = coeficientes[i];
            if (c == 0) {
                continue;
            }

            if (sb.isEmpty()) {
                sb.append(c < 0 ? "-" : "");
            } else {
                sb.append(c < 0 ? " - " : " + ");
            }
            double abs = Math.abs(c);
            if (i == 0 || Math.abs(abs - 1) > EPSILON) {
                sb.append(formatar(abs));
            }
            if (i >= 1) {
                sb.append('x');
            }
            if (i >= 2) {
                sb.append('^').append(i);
            }
        }
        return sb.toString();
    }

    private static String formatar(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-9 && Math.abs(v) < 1e15) {
            return Long.toString((long) Math.rint(v));
        }

        String s = String.format(java.util.Locale.ROOT, "%.4f", v);
        s = s.replaceAll("0+$", "");
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }
}
