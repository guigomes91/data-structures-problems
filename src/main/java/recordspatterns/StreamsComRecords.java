package recordspatterns;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.*;

/**
 * Exemplo: análise de pedidos de um e-commerce.
 */
public class StreamsComRecords {

    record Pedido(String id, String cliente, double valor) {
        Pedido {
            if (valor <= 0) {
                throw new IllegalArgumentException("Pedido " + id + " com valor inválido: " + valor);
            }
        }
    }

    record FaixaTicket(String nome) {
        static FaixaTicket de(Pedido pedido) {
            if (pedido.valor() < 100) return new FaixaTicket("BAIXO (< R$100)");
            if (pedido.valor() < 500) return new FaixaTicket("MEDIO (R$100-499)");
            return new FaixaTicket("ALTO (>= R$500)");
        }
    }

    // Resultado da agregação por faixa: quantidade + faturamento juntos, com nome.
    record ResumoFaixa(long quantidade, double faturamento) {
    }

    // Resumo geral do dia, montado com Collectors.teeing.
    record ResumoDia(long totalPedidos, double faturamentoTotal) {
    }

    public static void main(String[] args) {
        List<Pedido> pedidos = List.of(
                new Pedido("P001", "Ana", 89.90),
                new Pedido("P002", "Bruno", 450.00),
                new Pedido("P003", "Carla", 1200.50),
                new Pedido("P004", "Diego", 75.00),
                new Pedido("P005", "Elisa", 320.00),
                new Pedido("P006", "Fabio", 890.00),
                new Pedido("P007", "Gi", 55.90)
        );

        Map<FaixaTicket, ResumoFaixa> porFaixa = pedidos.stream()
                .collect(groupingBy(
                        FaixaTicket::de,
                        teeing(
                                counting(),
                                summingDouble(Pedido::valor),
                                ResumoFaixa::new
                        )
                ));

        System.out.println("== Pedidos por faixa de ticket ==");
        porFaixa.forEach((faixa, resumo) ->
                System.out.printf("%-20s -> %d pedido(s), R$ %.2f%n",
                        faixa.nome(), resumo.quantidade(), resumo.faturamento()));

        ResumoDia dia = pedidos.stream()
                .collect(teeing(
                        counting(),
                        summingDouble(Pedido::valor),
                        ResumoDia::new
                ));

        System.out.println();
        System.out.println("== Resumo do dia ==");
        System.out.printf("Total de pedidos: %d%n", dia.totalPedidos());
        System.out.printf("Faturamento:      R$ %.2f%n", dia.faturamentoTotal());

        Map<String, Long> versaoGenerica = pedidos.stream()
                .collect(groupingBy(p -> FaixaTicket.de(p).nome(), counting()));

        System.out.println();
        System.out.println("Versão genérica (só pra comparar): " + versaoGenerica);
    }
}