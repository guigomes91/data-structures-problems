package recordspatterns.unnamed.casos;

import recordspatterns.unnamed.dominio.Cliente;
import recordspatterns.unnamed.dominio.EventoPagamento;
import recordspatterns.unnamed.dominio.MetodoPagamento;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Caso 3: lambda que descarta um dos lados.
 * Cenario: reprocessamento do topico gera evento duplicado para o mesmo pedido.
 * A regra de idempotencia manda ficar com o primeiro que chegou.
 */
public class Caso3LambdaQueDescarta {

    record EventoRecebido(String pedidoId, EventoPagamento evento) {
    }

    /** Antes: um nome inventado so pra ocupar a posicao do segundo parametro. */
    static Map<String, EventoPagamento> antes(List<EventoRecebido> recebidos) {
        Map<String, EventoPagamento> porPedido = new LinkedHashMap<>();
        for (var recebido : recebidos) {
            porPedido.merge(recebido.pedidoId(), recebido.evento(),
                    (primeiro, duplicataIgnorada) -> primeiro);
        }
        return porPedido;
    }

    /** Depois: a assinatura diz que o segundo valor nao interessa. */
    static Map<String, EventoPagamento> depois(List<EventoRecebido> recebidos) {
        Map<String, EventoPagamento> porPedido = new LinkedHashMap<>();
        for (var recebido : recebidos) {
            porPedido.merge(recebido.pedidoId(), recebido.evento(), (primeiro, _) -> primeiro);
        }
        return porPedido;
    }

    public static void main(String[] args) {
        var ana = new Cliente("Ana", "ana@exemplo.com");

        var recebidos = List.of(
                new EventoRecebido("PED-1", new EventoPagamento.PagamentoAprovado(ana, new MetodoPagamento.Cartao("Visa", "4321"))),
                new EventoRecebido("PED-2", new EventoPagamento.PagamentoAprovado(ana, new MetodoPagamento.Pix("ana@exemplo.com"))),
                // reentrega do mesmo pedido: deve ser descartada
                new EventoRecebido("PED-1", new EventoPagamento.PagamentoAprovado(ana, new MetodoPagamento.Cartao("Visa", "0000"))));

        depois(recebidos).forEach((pedido, evento) ->
                System.out.println(pedido + " -> " + evento));
    }
}