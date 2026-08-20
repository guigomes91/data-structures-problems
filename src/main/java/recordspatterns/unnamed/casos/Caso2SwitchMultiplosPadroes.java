package recordspatterns.unnamed.casos;

import recordspatterns.unnamed.dominio.MetodoPagamento;

/**
 * Caso 2: varios padroes no mesmo case.
 */
public class Caso2SwitchMultiplosPadroes {

    /**
     * Antes: dois cases repetindo a mesma regra porque cada um precisa de binding.
     */
    static String antes(MetodoPagamento metodo) {
        return switch (metodo) {
            case MetodoPagamento.Pix p -> "Baixa automatica, sem antecipacao";
            case MetodoPagamento.Boleto b -> "Baixa automatica, sem antecipacao";
            case MetodoPagamento.Cartao c -> "Liquidacao em D+30, bandeira " + c.bandeira();
        };
    }

    static String depois(MetodoPagamento metodo) {
        return switch (metodo) {
            case MetodoPagamento.Pix _, MetodoPagamento.Boleto _ -> "Baixa automatica, sem antecipacao";
            case MetodoPagamento.Cartao c -> "Liquidacao em D+30, bandeira " + c.bandeira();
        };
    }

    public static void main(String[] args) {
        System.out.println(depois(new MetodoPagamento.Pix("ana@exemplo.com")));
        System.out.println(depois(new MetodoPagamento.Boleto("34191...")));
        System.out.println(depois(new MetodoPagamento.Cartao("Visa", "4321")));
    }
}
