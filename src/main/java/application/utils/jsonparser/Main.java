package application.utils.jsonparser;

import java.util.List;
import java.util.Map;

public class Main {

    private static final String EXEMPLO = """
            {
              "empresa": "Café & Código Ltda.",
              "fundacao": 2015,
              "ativa": true,
              "faturamento": 1.25e6,
              "endereco": null,
              "tags": ["java", "json", "\\u00e7\\u00e3o", "aspas \\"duplas\\"", "linha1\\nlinha2"],
              "usuarios": [
                {"nome": "Ana", "idade": 31, "admin": true, "linguagens": ["Java", "Kotlin"]},
                {"nome": "Bruno", "idade": 27, "admin": false, "linguagens": []},
                {"nome": "Carla", "idade": 45, "admin": false, "saldo": -1234.5E-2}
              ],
              "config": {"tema": "escuro", "limites": {"maximo": 9223372036854775807, "minimo": -0.001}}
            }
            """;

    public static void main(String[] args) {
        System.out.println("=== Interpretando documento de exemplo ===");
        JsonValor documento = JsonParser.parse(EXEMPLO);
        System.out.println("Tipo da raiz: " + documento.tipo());

        System.out.println("\n=== Saída formatada (indentação 2) ===");
        System.out.println(JsonEscritor.formatado(documento));

        System.out.println("\n=== Saída compacta ===");
        System.out.println(JsonEscritor.compacto(documento));

        System.out.println("\n=== Consultas por caminho ===");
        String[] caminhos = {
            "empresa", "usuarios[0].nome", "usuarios[0].linguagens[1]", "usuarios[2].saldo",
            "config.limites.maximo", "tags[2]", "faturamento", "endereco", "config[\"tema\"]"
        };
        for (String caminho : caminhos) {
            System.out.printf("%-28s -> %s%n", caminho, documento.buscar(caminho));
        }
        System.out.println("usuarios[9].nome existe? " + documento.buscarOpcional("usuarios[9].nome").isPresent());
        System.out.println("Nome do usuário 1 (texto puro): " + documento.buscar("usuarios[1].nome").comoTexto());
        System.out.println("Soma das idades: " + somarIdades(documento));

        System.out.println("\n=== Pattern matching sobre a hierarquia selada ===");
        for (JsonValor v : ((JsonValor.JsonObjeto) documento).membros().values()) {
            System.out.println("  " + descrever(v));
        }

        System.out.println("\n=== Conversão para objetos Java ===");
        @SuppressWarnings("unchecked")
        Map<String, Object> mapa = (Map<String, Object>) documento.paraJava();
        System.out.println("Classe: " + mapa.getClass().getSimpleName() + " | chaves: " + mapa.keySet());
        System.out.println("fundacao -> " + mapa.get("fundacao").getClass().getSimpleName()
                + " | faturamento -> " + mapa.get("faturamento").getClass().getSimpleName()
                + " | usuarios -> " + mapa.get("usuarios").getClass().getSimpleName());

        System.out.println("\n=== Verificação de ida e volta ===");
        JsonValor deCompacto = JsonParser.parse(JsonEscritor.compacto(documento));
        JsonValor deFormatado = JsonParser.parse(JsonEscritor.formatado(documento, 4));
        System.out.println("parse(compacto) == original: " + deCompacto.equals(documento));
        System.out.println("parse(formatado) == original: " + deFormatado.equals(documento));
        System.out.println("compacto estável: " + JsonEscritor.compacto(deCompacto).equals(JsonEscritor.compacto(documento)));

        System.out.println("\n=== Tratamento de entradas malformadas ===");
        List<String> invalidos = List.of(
            "{\"a\": 1,}",
            "[1, 2 3]",
            "{\"nome\": \"sem fim}",
            "{\"x\": \"\\q\"}",
            "{\"n\": 012}",
            "{\"n\": 1.}",
            "[tru]",
            "{\"a\": 1} lixo",
            "{\n  \"a\": 1,\n  \"b\" 2\n}",
            "{\"a\": 1, \"a\": 2}",
            "\"\\u12G4\"",
            ""
        );
        for (String entrada : invalidos) {
            try {
                JsonParser.parse(entrada);
                System.out.println("ERRO: entrada aceita indevidamente: " + entrada);
            } catch (JsonException e) {
                System.out.printf("%-26s -> %s%n", entrada.replace("\n", "\\n"), e.getMessage());
            }
        }
    }

    private static long somarIdades(JsonValor documento) {
        long soma = 0;
        JsonValor.JsonArray usuarios = (JsonValor.JsonArray) documento.buscar("usuarios");
        for (JsonValor usuario : usuarios.itens()) {
            soma += usuario.buscar("idade").comoLong();
        }
        return soma;
    }

    private static String descrever(JsonValor valor) {
        return switch (valor) {
            case JsonValor.JsonObjeto o   -> "objeto com " + o.membros().size() + " membros " + o.membros().keySet();
            case JsonValor.JsonArray a    -> "array com " + a.tamanho() + " itens";
            case JsonValor.JsonTexto t    -> "texto de " + t.valor().length() + " caracteres: " + t.valor();
            case JsonValor.JsonNumero n when n.ehInteiro() -> "inteiro " + n.valor();
            case JsonValor.JsonNumero n   -> "decimal " + n.valor();
            case JsonValor.JsonBooleano b -> "booleano " + b.valor();
            case JsonValor.JsonNulo n     -> "nulo";
        };
    }
}
