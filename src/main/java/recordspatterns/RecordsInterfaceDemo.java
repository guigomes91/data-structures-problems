package recordspatterns;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class RecordsInterfaceDemo {

    public interface Exportavel {

        String linhaCSV();

        default String linhaComTimestamp() {
            var ts = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            return ts + ";" + linhaCSV();
        }
    }

    public record Pedido(String id, BigDecimal total) implements Exportavel {

        public Pedido {
            if (total.signum() < 0) {
                throw new IllegalArgumentException("Total nao pode ser negativo");
            }
        }

        @Override
        public String linhaCSV() {
            return id + ";PEDIDO;" + total;
        }
    }

    public record Reembolso(String pedidoId, BigDecimal valor) implements Exportavel {

        @Override
        public String linhaCSV() {
            return pedidoId + ";REEMBOLSO;-" + valor;
        }
    }

    public record Estorno(String transacaoId, BigDecimal valor, String motivo)
            implements Exportavel {

        @Override
        public String linhaCSV() {
            return transacaoId + ";ESTORNO;-" + valor + ";" + motivo;
        }
    }

    public static void main(String[] args) {

        List<Exportavel> movimentos = List.of(
                new Pedido("P-101", new BigDecimal("250.00")),
                new Pedido("P-102", new BigDecimal("1399.90")),
                new Reembolso("P-098", new BigDecimal("80.00")),
                new Estorno("T-5544", new BigDecimal("39.90"), "cobranca duplicada")
        );

        System.out.println("=== Relatorio de fechamento ===");
        System.out.println("TIMESTAMP;ID;TIPO;VALOR");
        movimentos.forEach(m -> System.out.println(m.linhaComTimestamp()));

        String csv = movimentos.stream()
                .map(Exportavel::linhaCSV)
                .collect(Collectors.joining(System.lineSeparator()));

        System.out.println();
        System.out.println("=== CSV puro (sem timestamp) ===");
        System.out.println(csv);

        var pedido = new Pedido("P-101", new BigDecimal("250.00"));
        System.out.println();
        System.out.println("toString gerado: " + pedido);
        System.out.println("Acesso ao componente: " + pedido.total());
    }
}