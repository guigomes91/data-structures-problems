package recordspatterns.unnamed.dominio;

/**
 * Hierarquia selada de meios de pagamento.
 * Sendo selada, o switch sobre ela pode ser exaustivo sem default.
 */
public sealed interface MetodoPagamento {

    record Pix(String chave) implements MetodoPagamento {
    }

    record Cartao(String bandeira, String ultimosDigitos) implements MetodoPagamento {
    }

    record Boleto(String linhaDigitavel) implements MetodoPagamento {
    }
}
