package recordspatterns;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Record Patterns + instanceof (JEP 440, Java 21)
 */
public class RecordPatternsInstanceof {

    public static void main(String[] args) {
        MetodoPagamento pix = new Pix("caramelo@getcaramelo.dev", "260 - Gomesbank");
        MetodoPagamento cartao = new Cartao("Visa", 3, "4242");

        WebhookPagamento webhook = new WebhookPagamento(
                LocalDateTime.now(),
                new Cliente("Alicia Souza", "alicia@email.com"),
                new Transacao("TX-90817", new BigDecimal("349.90"), pix)
        );

        System.out.println(processarClassico(pix));
        System.out.println(processarTypePattern(pix));
        System.out.println(processarRecordPattern(pix));
        System.out.println(processarAninhado(new Transacao("TX-55123", new BigDecimal("1200.00"), cartao)));
        System.out.println(processarWebhookCompleto(webhook));
    }

    //Abordagem antiga: valida o tipo e ainda precisa do cast manual.
    static String processarClassico(MetodoPagamento metodo) {
        if (metodo instanceof Pix) {
            Pix pix = (Pix) metodo; // cast manual, redundante
            return "[Clássico] Pix na chave " + pix.chave() + " (" + pix.banco() + ")";
        }
        return "Método não suportado";
    }

     //Type Pattern (Java 16+): a variável de ligação elimina o cast,
     //mas você ainda navega componente por componente via accessors.
    static String processarTypePattern(MetodoPagamento metodo) {
        if (metodo instanceof Pix pix) { // 'pix' já vem tipado
            return "[Type Pattern] Pix na chave " + pix.chave() + " (" + pix.banco() + ")";
        }
        return "Método não suportado";
    }

    //Record Pattern (Java 21): o compilador DESCONSTRÓI o record,
    //chamando os accessors internamente. As variáveis já chegam prontas.
    static String processarRecordPattern(MetodoPagamento metodo) {
        if (metodo instanceof Pix(String chave, String banco)) {
            return "[Record Pattern] Pix na chave " + chave + " (" + banco + ")";
        }
        return "Método não suportado";
    }

     //Nested Record Pattern: uma Transacao carrega um MetodoPagamento.
     //Dá pra abrir os dois níveis em uma única expressão — e o match
     //só acontece se TODA a estrutura bater (transação COM cartão).
    static String processarAninhado(Transacao transacao) {
        if (transacao instanceof Transacao(String id, BigDecimal valor,
                                           Cartao(String bandeira, int parcelas, String finais))) {
            return "[Nested] Transação " + id + " de R$ " + valor
                    + " no " + bandeira + " final " + finais + " em " + parcelas + "x";
        }
        return "Transação sem cartão";
    }

    //var em padrões profundos: quando a estrutura tem 3+ níveis,
    //declarar todos os tipos vira ruído. O var mantém a inferência
    //forte do compilador com muito menos código.
    static String processarWebhookCompleto(Object payload) {
        if (payload instanceof WebhookPagamento(var recebidoEm,
                                                Cliente(var nomeCliente, var email),
                                                Transacao(var txId, var valor, Pix(var chave, var banco)))) {

            return "[Deep Nested] Webhook às " + recebidoEm
                    + ": " + nomeCliente + " pagou R$ " + valor
                    + " via Pix (" + banco + ") — transação " + txId;
        }
        return "Payload não reconhecido";
    }
}

// Hierarquia selada: o compilador conhece TODOS os métodos de pagamento possíveis
sealed interface MetodoPagamento permits Pix, Cartao, Boleto {}

record Pix(String chave, String banco) implements MetodoPagamento {}

record Cartao(String bandeira, int parcelas, String ultimosDigitos) implements MetodoPagamento {}

record Boleto(String codigoBarras, LocalDate vencimento) implements MetodoPagamento {}

// Estrutura aninhada típica de um payload de webhook
record Cliente(String nome, String email) {}

record Transacao(String id, BigDecimal valor, MetodoPagamento metodo) {}

record WebhookPagamento(LocalDateTime recebidoEm, Cliente cliente, Transacao transacao) {}