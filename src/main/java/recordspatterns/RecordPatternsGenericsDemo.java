package recordspatterns;

import java.math.BigDecimal;
import java.util.List;

/**
 * Java 21: Record Patterns com Generics
 *
 * Requisitos: JDK 21+ (Record Patterns finalizados na JEP 440)
 */
public class RecordPatternsGenericsDemo {

    // A estrutura é reutilizável, o conteúdo varia: caso clássico de record genérico
    public record Envelope<T>(T conteudo, String status) {}

    // O dado tem nome de negócio: record concreto
    public record Pagamento(String txId, BigDecimal valor) {}
    public record Cliente(String documento, String nome) {}

    public static void main(String[] args) {
        Envelope<Pagamento> resposta =
                new Envelope<>(new Pagamento("TX-90210", new BigDecimal("149.90")), "APROVADO");

        antesComTipoExplicito(resposta);
        depoisComInferencia(resposta);
        inferenciaEmSwitch(resposta);
        envelopeAninhado();
        umEnvelopeParaVariosTipos();
    }

    // ANTES: válido, mas o tipo aparece três vezes na mesma linha
    static void antesComTipoExplicito(Envelope<Pagamento> resposta) {
        if (resposta instanceof Envelope<Pagamento>(Pagamento pagamento, String status)) {
            System.out.println("[antes]  " + pagamento.txId() + " | " + status);
        }
    }

    // DEPOIS: o compilador infere os argumentos de tipo na desconstrução
    static void depoisComInferencia(Envelope<Pagamento> resposta) {
        if (resposta instanceof Envelope(var pagamento, var status)) {
            System.out.println("[depois] " + pagamento.txId() + " | " + status);
        }
    }

    // A inferência também vale no switch
    static void inferenciaEmSwitch(Envelope<Pagamento> resposta) {
        String resultado = switch (resposta) {
            case Envelope(var pagamento, String status) when "APROVADO".equals(status) ->
                    "processar " + pagamento.txId() + " no valor de R$ " + pagamento.valor();
            case Envelope(var pagamento, var status) ->
                    "ignorar " + pagamento.txId() + " com status " + status;
        };
        System.out.println("[switch] " + resultado);
    }

    // Aninhamento: a inferência atravessa todas as camadas
    static void envelopeAninhado() {
        // Cenário real: gateway repassa a resposta do provedor dentro do próprio envelope
        Envelope<Envelope<Pagamento>> doGateway =
                new Envelope<>(
                        new Envelope<>(new Pagamento("TX-55123", new BigDecimal("89.00")), "APROVADO"),
                        "OK");

        // Uma linha desconstrói as duas camadas, tudo checado em compilação
        if (doGateway instanceof Envelope(Envelope(var pagamento, var statusProvedor), var statusGateway)) {
            System.out.println("[aninhado] gateway=" + statusGateway
                    + " provedor=" + statusProvedor
                    + " tx=" + pagamento.txId());
        }
    }

    //O mesmo envelope servindo para tipos diferentes
    static void umEnvelopeParaVariosTipos() {
        List<Envelope<?>> respostas = List.of(
                new Envelope<>(new Pagamento("TX-11111", new BigDecimal("10.00")), "APROVADO"),
                new Envelope<>(new Cliente("12345678900", "Maria Souza"), "ENCONTRADO"));

        for (Envelope<?> envelope : respostas) {
            // Com Envelope<?> o compilador não conhece o T, então aqui quem
            // resolve é o pattern matching do conteúdo
            String saida = switch (envelope) {
                case Envelope(Pagamento p, var status) -> "pagamento " + p.txId() + " (" + status + ")";
                case Envelope(Cliente c, var status)   -> "cliente " + c.nome() + " (" + status + ")";
                case Envelope(var outro, var status)   -> "conteúdo inesperado: " + outro;
            };

            System.out.println("[vários tipos] " + saida);
        }
    }
}