package application.simuladores.bancario;

import java.util.Comparator;

public sealed interface ItemFila permits Cliente, FimDoExpediente {

    Comparator<ItemFila> ORDEM_DE_ATENDIMENTO = (a, b) -> switch (a) {
        case FimDoExpediente fa -> b instanceof FimDoExpediente ? 0 : 1;
        case Cliente ca -> switch (b) {
            case FimDoExpediente fb -> -1;
            case Cliente cb -> Comparator
                    .comparing((Cliente c) -> !c.tipo().isPrioritario())
                    .thenComparingLong(Cliente::senha)
                    .compare(ca, cb);
        };
    };
}
