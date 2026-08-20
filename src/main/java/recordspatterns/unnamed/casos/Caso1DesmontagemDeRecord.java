package recordspatterns.unnamed.casos;

import recordspatterns.unnamed.dominio.Cliente;
import recordspatterns.unnamed.dominio.EventoPagamento;
import recordspatterns.unnamed.dominio.MetodoPagamento;

/**
 * Caso 1: desmontar o Record sem declarar variavel que ninguem le.
 */
public class Caso1DesmontagemDeRecord {

    /** Antes: dois nomes declarados so pra satisfazer o compilador. */
    static String antes(EventoPagamento evento) {
        if (evento instanceof EventoPagamento.PagamentoAprovado(
                Cliente cliente, MetodoPagamento.Cartao(var bandeira, var fim))) {
            // cliente e bandeira geram warning de unused no IntelliJ e no Sonar
            return "Cartao final " + fim;
        }
        return "Evento ignorado";
    }

    static String depois(EventoPagamento evento) {
        if (evento instanceof EventoPagamento.PagamentoAprovado(_, MetodoPagamento.Cartao(_, var fim))) {
            return "Cartao final " + fim;
        }
        return "Evento ignorado";
    }

    static String nuanceDeNull(EventoPagamento evento) {
        if (evento instanceof EventoPagamento.PagamentoAprovado(_, MetodoPagamento.Cartao(_, var fim))) {
            return "casou, final " + fim;
        }
        return "nao casou";
    }

    public static void main(String[] args) {
        var comCartao = new EventoPagamento.PagamentoAprovado(
                new Cliente("Ana", "ana@exemplo.com"),
                new MetodoPagamento.Cartao("Visa", "4321"));

        var comBoleto = new EventoPagamento.PagamentoAprovado(
                new Cliente("Bruno", "bruno@exemplo.com"),
                new MetodoPagamento.Boleto("34191..."));

        var clienteNulo = new EventoPagamento.PagamentoAprovado(null, new MetodoPagamento.Cartao("Elo", "9911"));

        var metodoNulo = new EventoPagamento.PagamentoAprovado(new Cliente("Caio", "caio@exemplo.com"), null);

        System.out.println("antes(cartao)        = " + antes(comCartao));
        System.out.println("depois(cartao)       = " + depois(comCartao));
        System.out.println("depois(boleto)       = " + depois(comBoleto));
        System.out.println("cliente null         = " + nuanceDeNull(clienteNulo));
        System.out.println("metodo null          = " + nuanceDeNull(metodoNulo));
    }
}
