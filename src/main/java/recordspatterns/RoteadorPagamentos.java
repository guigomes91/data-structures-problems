package recordspatterns;

/**
 * getcaramelo.dev | Série Java Moderno: Record Patterns
 *
 * Guarded Patterns no Java 21: regras de negócio direto no switch.
 *   - Record Patterns (JEP 440): desestruturação de records no case
 *   - Pattern Matching for switch (JEP 441): cláusula `when` para guardas
 */

import java.math.BigDecimal;
import java.util.List;

public class RoteadorPagamentos {

    interface Pagamento {}

    record Pix(BigDecimal valor, String chave) implements Pagamento {

        // Construtor compacto: validação na entrada, sem redeclarar componentes
        Pix {
            if (valor == null || valor.signum() <= 0) {
                throw new IllegalArgumentException("Pix exige valor positivo");
            }
            if (chave == null || chave.isBlank()) {
                throw new IllegalArgumentException("Pix exige chave");
            }
        }
    }

    record Cartao(BigDecimal valor, int parcelas) implements Pagamento {

        Cartao {
            if (valor == null || valor.signum() <= 0) {
                throw new IllegalArgumentException("Cartão exige valor positivo");
            }
            if (parcelas < 1) {
                throw new IllegalArgumentException("Parcelas mínimas: 1");
            }
        }
    }

    record Boleto(BigDecimal valor, String codigoBarras) implements Pagamento {}

    static final BigDecimal LIMITE_ANTIFRAUDE = new BigDecimal("10000.00");
    static final int MAX_PARCELAS = 12;

    static String rotearComInstanceof(Pagamento pagamento) {
        if (pagamento instanceof Pix(var valor, var chave)
                && valor.compareTo(LIMITE_ANTIFRAUDE) > 0) {
            return encaminharParaAnaliseManual(pagamento);
        }
        if (pagamento instanceof Pix(var valor, var chave)) {
            return aprovarInstantaneo(chave, valor);
        }
        return registrarPendencia(pagamento);
    }

    static String rotear(Pagamento pagamento) {
        return switch (pagamento) {
            case Pix(var valor, var chave) when valor.compareTo(LIMITE_ANTIFRAUDE) > 0 ->
                    encaminharParaAnaliseManual(pagamento);

            case Pix(var valor, var chave) ->
                    aprovarInstantaneo(chave, valor);

            case Cartao(var valor, var parcelas) when parcelas > MAX_PARCELAS ->
                    rejeitar("Parcelamento acima do permitido: " + parcelas + "x");

            case Cartao(var valor, var parcelas) ->
                    enviarParaAdquirente(valor, parcelas);

            default -> registrarPendencia(pagamento);
        };
    }

    static String encaminharParaAnaliseManual(Pagamento pagamento) {
        return "[ANÁLISE MANUAL] Acima do limite antifraude: " + pagamento;
    }

    static String aprovarInstantaneo(String chave, BigDecimal valor) {
        return "[APROVADO] Pix de R$ " + valor + " para a chave " + chave;
    }

    static String rejeitar(String motivo) {
        return "[REJEITADO] " + motivo;
    }

    static String enviarParaAdquirente(BigDecimal valor, int parcelas) {
        return "[ADQUIRENTE] Cartão de R$ " + valor + " em " + parcelas + "x";
    }

    static String registrarPendencia(Pagamento pagamento) {
        return "[PENDÊNCIA] Tipo sem regra dedicada: " + pagamento;
    }

    public static void main(String[] args) {
        List<Pagamento> pagamentos = List.of(
                new Pix(new BigDecimal("150.00"), "dev@getcaramelo.dev"),
                new Pix(new BigDecimal("15000.00"), "fornecedor@empresa.com"),
                new Cartao(new BigDecimal("2400.00"), 6),
                new Cartao(new BigDecimal("2400.00"), 24),
                new Boleto(new BigDecimal("890.00"), "34191.79001 01043.510047")
        );

        System.out.println("-- switch + when (JEP 440 + 441) --");
        pagamentos.forEach(p -> System.out.println(rotear(p)));

        System.out.println();
        System.out.println("-- instanceof + && (flow scoping) --");
        pagamentos.forEach(p -> System.out.println(rotearComInstanceof(p)));
    }
}