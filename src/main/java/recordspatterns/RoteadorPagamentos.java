package recordspatterns;

import java.math.BigDecimal;
import java.util.List;

/**
 * Java 21 - Switch + Record Patterns (JEP 440)
 * Roteamento de eventos de pagamento com deconstrução de records.
 */
public class RoteadorPagamentos {

    // ----- Modelo de domínio -----
    record Portador(String nome, String documento) {}

    interface EventoPagamento {}

    record PagamentoPix(String chave, BigDecimal valor) implements EventoPagamento {}

    record PagamentoCartao(BigDecimal valor, Portador portador) implements EventoPagamento {}

    record PagamentoBoleto(String linhaDigitavel, BigDecimal valor) implements EventoPagamento {}

    // ----- Roteamento com switch + record patterns -----
    static String triagem(EventoPagamento evento) {
        return switch (evento) {
            // Deconstrução direta: tipo testado e campos extraídos na mesma linha
            case PagamentoPix(var chave, var valor) ->
                    "Pix de R$ " + valor + " recebido na chave " + chave;

            // Deconstrução aninhada: desmonta o Portador dentro do PagamentoCartao
            case PagamentoCartao(var valor, Portador(var nome, var doc)) ->
                    "Cartão de " + nome + " (doc " + doc + "): R$ " + valor;

            // Guarded pattern: condição extra direto no case
            case PagamentoBoleto(var linha, var valor) when valor.compareTo(new BigDecimal("5000")) > 0 ->
                    "Boleto de alto valor (R$ " + valor + "): enviar para análise manual";

            case PagamentoBoleto(var linha, var valor) ->
                    "Boleto de R$ " + valor + " aguardando compensação";

            default -> "Evento não mapeado: " + evento;
        };
    }

    // ----- Simulação de eventos chegando do gateway -----
    public static void main(String[] args) {
        var eventos = List.of(
                new PagamentoPix("financeiro@loja.com.br", new BigDecimal("189.90")),
                new PagamentoCartao(new BigDecimal("1250.00"),
                        new Portador("Ana Souza", "123.456.789-00")),
                new PagamentoBoleto("34191.79001 01043.510047", new BigDecimal("7800.00")),
                new PagamentoBoleto("34191.79001 01043.510055", new BigDecimal("320.00"))
        );

        eventos.forEach(evento -> System.out.println(triagem(evento)));
    }
}