package recordspatterns.unnamed.casos;

import recordspatterns.unnamed.dominio.Cliente;
import recordspatterns.unnamed.dominio.EventoPagamento;
import recordspatterns.unnamed.dominio.MetodoPagamento;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * Bonus: os outros dois lugares onde o _ vale como variavel sem nome.
 */
public class Caso5Bonus {

    /** For-each onde so o numero de itens importa. */
    static int contar(List<EventoPagamento> eventos) {
        int total = 0;
        for (var _ : eventos) {
            total++;
        }
        return total;
    }

    /**
     * Efeito colateral proposital: descartar os N primeiros da fila.
     * O retorno do remove() nao interessa, mas a chamada precisa acontecer.
     */
    static void descartarPrimeiros(Queue<EventoPagamento> fila, int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            var _ = fila.remove();
        }
    }

    public static void main(String[] args) {
        var ana = new Cliente("Ana", "ana@exemplo.com");

        Queue<EventoPagamento> fila = new ArrayDeque<>(List.of(
                new EventoPagamento.PagamentoAprovado(ana, new MetodoPagamento.Cartao("Visa", "4321")),
                new EventoPagamento.PagamentoAprovado(ana, new MetodoPagamento.Pix("ana@exemplo.com")),
                new EventoPagamento.PagamentoAprovado(ana, new MetodoPagamento.Cartao("Elo", "9911"))));

        System.out.println("na fila: " + contar(List.copyOf(fila)));
        descartarPrimeiros(fila, 2);
        System.out.println("depois do descarte: " + contar(List.copyOf(fila)));
    }
}