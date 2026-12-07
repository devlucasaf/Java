package application.utils.jsonparser;

import application.utils.jsonparser.JsonValor.JsonArray;
import application.utils.jsonparser.JsonValor.JsonBooleano;
import application.utils.jsonparser.JsonValor.JsonNulo;
import application.utils.jsonparser.JsonValor.JsonNumero;
import application.utils.jsonparser.JsonValor.JsonObjeto;
import application.utils.jsonparser.JsonValor.JsonTexto;

import java.util.Iterator;
import java.util.Map;

public final class JsonEscritor {

    private JsonEscritor() {
    }

    public static String compacto(JsonValor valor) {
        StringBuilder sb = new StringBuilder();
        escrever(valor, sb, 0, 0);
        return sb.toString();
    }

    public static String formatado(JsonValor valor) {
        return formatado(valor, 2);
    }

    public static String formatado(JsonValor valor, int indentacao) {
        if (indentacao < 1) {
            throw new IllegalArgumentException("Indentação deve ser >= 1");
        }

        StringBuilder sb = new StringBuilder();
        escrever(valor, sb, indentacao, 0);
        return sb.toString();
    }

    private static void escrever(JsonValor valor, StringBuilder sb, int indentacao, int nivel) {
        switch (valor) {
            case JsonObjeto o   -> escreverObjeto(o, sb, indentacao, nivel);
            case JsonArray a    -> escreverArray(a, sb, indentacao, nivel);
            case JsonTexto t    -> escreverTexto(t.valor(), sb);
            case JsonNumero n   -> sb.append(n.valor());
            case JsonBooleano b -> sb.append(b.valor());
            case JsonNulo n     -> sb.append("null");
        }
    }

    private static void escreverObjeto(JsonObjeto objeto, StringBuilder sb, int indentacao, int nivel) {
        if (objeto.membros().isEmpty()) {
            sb.append("{}");
            return;
        }

        sb.append('{');
        Iterator<Map.Entry<String, JsonValor>> it = objeto.membros().entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, JsonValor> membro = it.next();
            quebrarLinha(sb, indentacao, nivel + 1);
            escreverTexto(membro.getKey(), sb);
            sb.append(indentacao > 0 ? ": " : ":");
            escrever(membro.getValue(), sb, indentacao, nivel + 1);
            if (it.hasNext()) {
                sb.append(',');
            }
        }
        quebrarLinha(sb, indentacao, nivel);
        sb.append('}');
    }

    private static void escreverArray(JsonArray array, StringBuilder sb, int indentacao, int nivel) {
        if (array.itens().isEmpty()) {
            sb.append("[]");
            return;
        }

        sb.append('[');
        for (int i = 0; i < array.tamanho(); i++) {
            quebrarLinha(sb, indentacao, nivel + 1);
            escrever(array.obter(i), sb, indentacao, nivel + 1);
            if (i < array.tamanho() - 1) {
                sb.append(',');
            }
        }
        quebrarLinha(sb, indentacao, nivel);
        sb.append(']');
    }

    private static void quebrarLinha(StringBuilder sb, int indentacao, int nivel) {
        if (indentacao > 0) {
            sb.append('\n').append(" ".repeat(indentacao * nivel));
        }
    }

    private static void escreverTexto(String texto, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"'  -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
