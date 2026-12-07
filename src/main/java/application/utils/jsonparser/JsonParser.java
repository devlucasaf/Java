package application.utils.jsonparser;

import application.utils.jsonparser.JsonValor.JsonArray;
import application.utils.jsonparser.JsonValor.JsonBooleano;
import application.utils.jsonparser.JsonValor.JsonNulo;
import application.utils.jsonparser.JsonValor.JsonNumero;
import application.utils.jsonparser.JsonValor.JsonObjeto;
import application.utils.jsonparser.JsonValor.JsonTexto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JsonParser {
    private static final int PROFUNDIDADE_MAXIMA = 1000;

    private final String texto;
    private int          pos;
    private int          profundidade;

    private JsonParser(String texto) {
        this.texto = texto;
    }

    public static JsonValor parse(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("Texto JSON não pode ser nulo");
        }

        JsonParser parser = new JsonParser(texto);
        parser.pularEspacos();
        JsonValor valor = parser.lerValor();
        parser.pularEspacos();
        if (parser.pos < texto.length()) {
            throw parser.erro("Conteúdo inesperado após o fim do documento: '" + texto.charAt(parser.pos) + "'");
        }
        return valor;
    }

    private JsonValor lerValor() {
        if (pos >= texto.length()) {
            throw erro("Fim inesperado da entrada, esperado um valor");
        }

        char c = texto.charAt(pos);
        return switch (c) {
            case '{' -> lerObjeto();
            case '[' -> lerArray();
            case '"' -> new JsonTexto(lerTexto());
            case 't' -> lerLiteral("true", JsonBooleano.VERDADEIRO);
            case 'f' -> lerLiteral("false", JsonBooleano.FALSO);
            case 'n' -> lerLiteral("null", JsonNulo.INSTANCIA);
            default -> {
                if (c == '-' || (c >= '0' && c <= '9')) {
                    yield lerNumero();
                }
                throw erro("Caractere inesperado '" + c + "', esperado um valor");
            }
        };
    }

    private JsonObjeto lerObjeto() {
        entrarNivel();
        pos++;
        Map<String, JsonValor> membros = new LinkedHashMap<>();
        pularEspacos();
        if (consumir('}')) {
            profundidade--;
            return new JsonObjeto(membros);
        }

        while (true) {
            pularEspacos();
            if (pos >= texto.length() || texto.charAt(pos) != '"') {
                throw erro("Esperada chave entre aspas no objeto");
            }

            int inicioChave = pos;
            String chave = lerTexto();
            if (membros.containsKey(chave)) {
                pos = inicioChave;
                throw erro("Chave duplicada \"" + chave + "\"");
            }

            pularEspacos();
            esperar(':', "Esperado ':' após a chave \"" + chave + "\"");
            pularEspacos();
            membros.put(chave, lerValor());
            pularEspacos();
            if (consumir('}')) {
                break;
            }
            esperar(',', "Esperado ',' ou '}' no objeto");
            pularEspacos();
            if (pos < texto.length() && texto.charAt(pos) == '}') {
                throw erro("Vírgula sobrando antes de '}'");
            }
        }
        profundidade--;
        return new JsonObjeto(membros);
    }

    private JsonArray lerArray() {
        entrarNivel();
        pos++;
        List<JsonValor> itens = new ArrayList<>();
        pularEspacos();
        if (consumir(']')) {
            profundidade--;
            return new JsonArray(itens);
        }

        while (true) {
            pularEspacos();
            itens.add(lerValor());
            pularEspacos();
            if (consumir(']')) {
                break;
            }
            esperar(',', "Esperado ',' ou ']' no array");
            pularEspacos();
            if (pos < texto.length() && texto.charAt(pos) == ']') {
                throw erro("Vírgula sobrando antes de ']'");
            }
        }
        profundidade--;
        return new JsonArray(itens);
    }

    private String lerTexto() {
        int inicio = pos;
        pos++;
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= texto.length()) {
                pos = inicio;
                throw erro("Texto não terminado");
            }

            char c = texto.charAt(pos);
            if (c == '"') {
                pos++;
                return sb.toString();
            }
            if (c < 0x20) {
                throw erro("Caractere de controle não escapado dentro de texto (código " + (int) c + ")");
            }
            if (c != '\\') {
                sb.append(c);
                pos++;
                continue;
            }

            if (pos + 1 >= texto.length()) {
                throw erro("Escape incompleto no fim da entrada");
            }
            char e = texto.charAt(pos + 1);
            switch (e) {
                case '"'  -> sb.append('"');
                case '\\' -> sb.append('\\');
                case '/'  -> sb.append('/');
                case 'b'  -> sb.append('\b');
                case 'f'  -> sb.append('\f');
                case 'n'  -> sb.append('\n');
                case 'r'  -> sb.append('\r');
                case 't'  -> sb.append('\t');
                case 'u'  -> {
                    if (pos + 6 > texto.length()) {
                        throw erro("Escape \\u incompleto");
                    }
                    String hex = texto.substring(pos + 2, pos + 6);
                    if (!hex.matches("[0-9a-fA-F]{4}")) {
                        throw erro("Escape \\u inválido: \\u" + hex);
                    }
                    sb.append((char) Integer.parseInt(hex, 16));
                    pos += 4;
                }
                default -> throw erro("Escape inválido '\\" + e + "'");
            }
            pos += 2;
        }
    }

    private JsonNumero lerNumero() {
        int inicio = pos;
        boolean inteiro = true;
        consumir('-');
        if (consumir('0')) {
            if (pos < texto.length() && Character.isDigit(texto.charAt(pos))) {
                throw erro("Zeros à esquerda não são permitidos em números");
            }
        } else if (!lerDigitos()) {
            throw erro("Esperado dígito no número");
        }

        if (consumir('.')) {
            inteiro = false;
            if (!lerDigitos()) {
                throw erro("Esperado dígito após o ponto decimal");
            }
        }
        if (pos < texto.length() && (texto.charAt(pos) == 'e' || texto.charAt(pos) == 'E')) {
            inteiro = false;
            pos++;
            if (!consumir('+')) {
                consumir('-');
            }
            if (!lerDigitos()) {
                throw erro("Esperado dígito no expoente");
            }
        }

        String numero = texto.substring(inicio, pos);
        if (inteiro) {
            try {
                return JsonNumero.de(Long.parseLong(numero));
            } catch (NumberFormatException e) {
                // inteiro grande demais para long: cai para double
            }
        }
        double valor = Double.parseDouble(numero);
        if (!Double.isFinite(valor)) {
            pos = inicio;
            throw erro("Número fora do intervalo representável: " + numero);
        }
        return JsonNumero.de(valor);
    }

    private boolean lerDigitos() {
        int inicio = pos;
        while (pos < texto.length() && texto.charAt(pos) >= '0' && texto.charAt(pos) <= '9') {
            pos++;
        }
        return pos > inicio;
    }

    private JsonValor lerLiteral(String literal, JsonValor valor) {
        if (!texto.startsWith(literal, pos)) {
            throw erro("Literal inválido, esperado '" + literal + "'");
        }

        pos += literal.length();
        return valor;
    }

    // --- AUXILIARES ---

    private void entrarNivel() {
        if (++profundidade > PROFUNDIDADE_MAXIMA) {
            throw erro("Aninhamento excede a profundidade máxima de " + PROFUNDIDADE_MAXIMA);
        }
    }

    private void pularEspacos() {
        while (pos < texto.length()) {
            char c = texto.charAt(pos);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                return;
            }
            pos++;
        }
    }

    private boolean consumir(char esperado) {
        if (pos < texto.length() && texto.charAt(pos) == esperado) {
            pos++;
            return true;
        }
        return false;
    }

    private void esperar(char esperado, String mensagem) {
        if (!consumir(esperado)) {
            String encontrado = pos < texto.length() ? "'" + texto.charAt(pos) + "'" : "fim da entrada";
            throw erro(mensagem + ", encontrado " + encontrado);
        }
    }

    private JsonException erro(String mensagem) {
        int linha = 1;
        int coluna = 1;
        int limite = Math.min(pos, texto.length());
        for (int i = 0; i < limite; i++) {
            if (texto.charAt(i) == '\n') {
                linha++;
                coluna = 1;
            } else {
                coluna++;
            }
        }
        return new JsonException(mensagem, linha, coluna);
    }
}
