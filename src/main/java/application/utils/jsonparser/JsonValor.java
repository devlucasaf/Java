package application.utils.jsonparser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public sealed interface JsonValor
        permits JsonValor.JsonObjeto, JsonValor.JsonArray, JsonValor.JsonTexto,
                JsonValor.JsonNumero, JsonValor.JsonBooleano, JsonValor.JsonNulo {

    record JsonObjeto(Map<String, JsonValor> membros) implements JsonValor {
        public JsonObjeto {
            membros = Collections.unmodifiableMap(new LinkedHashMap<>(membros));
        }

        public JsonValor obter(String chave) {
            return membros.get(chave);
        }

        @Override
        public String toString() {
            return JsonEscritor.compacto(this);
        }
    }

    record JsonArray(List<JsonValor> itens) implements JsonValor {
        public JsonArray {
            itens = List.copyOf(itens);
        }

        public JsonValor obter(int indice) {
            return itens.get(indice);
        }

        public int tamanho() {
            return itens.size();
        }

        @Override
        public String toString() {
            return JsonEscritor.compacto(this);
        }
    }

    record JsonTexto(String valor) implements JsonValor {
        public JsonTexto {
            if (valor == null) {
                throw new IllegalArgumentException("Texto JSON não pode ser nulo");
            }
        }

        @Override
        public String toString() {
            return JsonEscritor.compacto(this);
        }
    }

    record JsonNumero(Number valor) implements JsonValor {
        public JsonNumero {
            if (!(valor instanceof Long) && !(valor instanceof Double)) {
                throw new IllegalArgumentException("Número JSON deve ser Long ou Double");
            }
            if (valor instanceof Double d && !Double.isFinite(d)) {
                throw new IllegalArgumentException("Número JSON deve ser finito: " + d);
            }
        }

        public static JsonNumero de(long valor) {
            return new JsonNumero(valor);
        }

        public static JsonNumero de(double valor) {
            return new JsonNumero(valor);
        }

        public boolean ehInteiro() {
            return valor instanceof Long;
        }

        @Override
        public String toString() {
            return JsonEscritor.compacto(this);
        }
    }

    record JsonBooleano(boolean valor) implements JsonValor {
        public static final JsonBooleano VERDADEIRO = new JsonBooleano(true);
        public static final JsonBooleano FALSO      = new JsonBooleano(false);

        @Override
        public String toString() {
            return Boolean.toString(valor);
        }
    }

    record JsonNulo() implements JsonValor {
        public static final JsonNulo INSTANCIA = new JsonNulo();

        @Override
        public String toString() {
            return "null";
        }
    }

    // --- CONVERSOES ---

    default String comoTexto() {
        if (this instanceof JsonTexto t) {
            return t.valor();
        }

        throw new IllegalStateException("Valor não é texto: " + tipo());
    }

    default double comoDouble() {
        if (this instanceof JsonNumero n) {
            return n.valor().doubleValue();
        }

        throw new IllegalStateException("Valor não é número: " + tipo());
    }

    default long comoLong() {
        if (this instanceof JsonNumero n) {
            return n.valor().longValue();
        }

        throw new IllegalStateException("Valor não é número: " + tipo());
    }

    default boolean comoBooleano() {
        if (this instanceof JsonBooleano b) {
            return b.valor();
        }

        throw new IllegalStateException("Valor não é booleano: " + tipo());
    }

    default String tipo() {
        return switch (this) {
            case JsonObjeto o   -> "objeto";
            case JsonArray a    -> "array";
            case JsonTexto t    -> "texto";
            case JsonNumero n   -> "número";
            case JsonBooleano b -> "booleano";
            case JsonNulo n     -> "nulo";
        };
    }

    default Object paraJava() {
        return switch (this) {
            case JsonObjeto o -> {
                Map<String, Object> mapa = new LinkedHashMap<>();
                o.membros().forEach((k, v) -> mapa.put(k, v.paraJava()));
                yield mapa;
            }
            case JsonArray a -> {
                List<Object> lista = new ArrayList<>();
                a.itens().forEach(v -> lista.add(v.paraJava()));
                yield lista;
            }
            case JsonTexto t    -> t.valor();
            case JsonNumero n   -> n.valor();
            case JsonBooleano b -> b.valor();
            case JsonNulo n     -> null;
        };
    }

    // --- CONSULTA POR CAMINHO ---

    default JsonValor buscar(String caminho) {
        return buscarOpcional(caminho)
                .orElseThrow(() -> new NoSuchElementException("Caminho não encontrado: " + caminho));
    }

    default Optional<JsonValor> buscarOpcional(String caminho) {
        if (caminho == null) {
            throw new IllegalArgumentException("Caminho não pode ser nulo");
        }

        JsonValor atual = this;
        int i = 0;
        int n = caminho.length();
        while (i < n && atual != null) {
            char c = caminho.charAt(i);
            if (c == '.') {
                i++;
                continue;
            }

            if (c == '[') {
                int fim = caminho.indexOf(']', i);
                if (fim < 0) {
                    throw new IllegalArgumentException("Colchete não fechado no caminho: " + caminho);
                }

                String indiceTexto = caminho.substring(i + 1, fim).trim();
                if (indiceTexto.length() >= 2 && indiceTexto.startsWith("\"") && indiceTexto.endsWith("\"")) {
                    String chave = indiceTexto.substring(1, indiceTexto.length() - 1);
                    atual = atual instanceof JsonObjeto o ? o.obter(chave) : null;
                } else {
                    int indice;
                    try {
                        indice = Integer.parseInt(indiceTexto);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Índice inválido \"" + indiceTexto + "\" no caminho: " + caminho);
                    }
                    atual = atual instanceof JsonArray a && indice >= 0 && indice < a.tamanho() ? a.obter(indice) : null;
                }
                i = fim + 1;
            } else {
                int fim = i;
                while (fim < n && caminho.charAt(fim) != '.' && caminho.charAt(fim) != '[') {
                    fim++;
                }
                String chave = caminho.substring(i, fim);
                atual = atual instanceof JsonObjeto o ? o.obter(chave) : null;
                i = fim;
            }
        }
        return Optional.ofNullable(atual);
    }
}
