package recordspatterns.unnamed.dominio;

/**
 * Evento que chega do gateway na fila de pagamentos.
 */
public sealed interface EventoPagamento {

    record PagamentoAprovado(Cliente cliente, MetodoPagamento metodo) implements EventoPagamento {
    }

    record PagamentoRecusado(Cliente cliente, String motivo) implements EventoPagamento {
    }
}
