package recordspatterns;

/**
 * getcaramelo.dev · Série Java Moderno · Record Patterns (JEP 440) + Guarded Patterns
 */
public class PagamentoWebhookDemo {

    sealed interface EventoPagamento permits PagamentoAprovado, PagamentoRecusado {}

    record PagamentoAprovado(String pedidoId, Cartao cartao, double valor)
            implements EventoPagamento {}

    record Cartao(String bandeira, String ultimosDigitos) {}

    record PagamentoRecusado(String pedidoId, String motivo)
            implements EventoPagamento {}

    public static void main(String[] args) {
        // Pagamento no cartão: payload completo
        var pagamentoCartao = new PagamentoAprovado(
                "PED-84312", new Cartao("VISA", "4412"), 289.90);

        // Pagamento via Pix: o gateway envia cartao = null
        var pagamentoPix = new PagamentoAprovado("PED-84313", null, 149.90);

        System.out.println("Payload íntegro (cartão)");
        System.out.println(processaComSwitch(pagamentoCartao));

        System.out.println("\nPayload com cartao = null (Pix) + instanceof sem guarda");
        try {
            processaSemProtecao(pagamentoPix);
        } catch (NullPointerException e) {
            System.err.println("NPE em produção às 3h da manhã: " + e.getMessage());
        }

        System.out.println("\nMesmos payloads, agora com guarded patterns");
        System.out.println(processaComSwitch(pagamentoPix));
        System.out.println(processaComInstanceof(pagamentoPix));
        System.out.println(processaComSwitch(null));
    }

    /**
     * O record pattern casa com PagamentoAprovado mesmo
     * quando o componente cartao é null. A desconstrução não faz
     * null-check dos componentes internos.
     */
    static void processaSemProtecao(EventoPagamento evento) {
        if (evento instanceof PagamentoAprovado(String pedidoId, Cartao cartao, double valor)) {
            System.out.printf("Pedido %s aprovado no %s final %s%n",
                    pedidoId, cartao.bandeira(), cartao.ultimosDigitos());
        }
    }

    /**
     * Solução 1: switch com case null explícito + guarded pattern (when).
     * A guarda intercepta o estado "aprovado sem cartão" antes do caso geral.
     */
    static String processaComSwitch(EventoPagamento evento) {
        return switch (evento) {
            case null ->
                    "[switch] Webhook vazio recebido. Logar e descartar.";

            case PagamentoAprovado(String pedidoId, Cartao cartao, double valor)
                    when cartao == null ->
                    "[switch] Pedido %s aprovado via Pix: R$ %.2f".formatted(pedidoId, valor);

            case PagamentoAprovado(String pedidoId, Cartao cartao, double valor) ->
                    "[switch] Pedido %s aprovado no %s final %s: R$ %.2f"
                            .formatted(pedidoId, cartao.bandeira(), cartao.ultimosDigitos(), valor);

            case PagamentoRecusado(String pedidoId, String motivo) ->
                    "[switch] Pedido %s recusado: %s".formatted(pedidoId, motivo);
        };
    }

    /**
     * Solução 2: instanceof com a checagem de null combinada no &&.
     * O instanceof em si já é null-safe na raiz; a guarda cuida do componente.
     */
    static String processaComInstanceof(EventoPagamento evento) {
        if (evento instanceof PagamentoAprovado(String pedidoId, Cartao cartao, double valor)
                && cartao == null) {
            return "[instanceof] Pedido %s aprovado via Pix: R$ %.2f".formatted(pedidoId, valor);
        }

        if (evento instanceof PagamentoAprovado(String pedidoId, Cartao cartao, double valor)) {
            return "[instanceof] Pedido %s aprovado no %s final %s: R$ %.2f"
                    .formatted(pedidoId, cartao.bandeira(), cartao.ultimosDigitos(), valor);
        }

        return "[instanceof] Evento não tratado.";
    }
}