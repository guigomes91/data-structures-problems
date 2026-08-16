package recordspatterns;

/*
 * Java 21 - Record Patterns (JEP 440) + Pattern Matching for switch (JEP 441)
 *
 * Cenário: tela de busca de catálogo de e-commerce.
 * O formulário monta uma árvore de filtros dinamicamente. Como o usuário quase
 * nunca preenche todos os campos, a árvore chega no backend cheia de nó inútil:
 * termo de busca em branco, faixa de preço sem limite nenhum.
 *
 * Se ninguém simplifica essa árvore antes de virar SQL, o banco recebe
 * predicados como "descricao LIKE '%%'", que jogam o plano de execução
 * pra full scan e derrubam o uso de índice.
 */
public class FiltroCatalogoDemo {

    public static void main(String[] args) {

        // Árvore como ela chega da tela: categoria preenchida, busca livre em
        // branco, faixa de preço sem min e sem max, e um OU de marcas.
        Filtro daTela = new E(
                new E(new Campo("categoria", "tenis"),
                        new Texto("   ")),
                new E(new Faixa(null, null),
                        new Ou(new Campo("marca", "caramelo"),
                                new Campo("marca", "vira-lata")))
        );

        System.out.println("-- Árvore recebida do formulário --");
        System.out.println(daTela);
        System.out.println("\nSQL gerado sem simplificar:");
        System.out.println("WHERE " + paraSql(daTela));

        Filtro classico = simplificarClassico(daTela);
        Filtro moderno = simplificar(daTela);

        System.out.println("\n-- Abordagem clássica (instanceof aninhado) --");
        System.out.println(classico);

        System.out.println("\n-- Abordagem moderna (Record Patterns + switch) --");
        System.out.println(moderno);

        System.out.println("\nSQL gerado depois de simplificar:");
        System.out.println("WHERE " + paraSql(moderno));

        System.out.println("\nMesmo resultado nas duas abordagens? " + classico.equals(moderno));
    }

    /*
     * ANTES: type patterns do instanceof.
     * Cada regra nova empilha mais um else if com checagem de
     * tipo, chamada de getter e validação manual. A intenção da regra fica
     * escondida no meio da mecânica de extração.
     */
    public static Filtro simplificarClassico(Filtro filtro) {
        if (filtro instanceof E e) {
            if (e.esquerda() instanceof Campo campo
                    && e.direita() instanceof Texto texto
                    && texto.termo().isBlank()) {
                return campo;
            } else if (e.esquerda() instanceof Texto texto
                    && e.direita() instanceof Campo campo
                    && texto.termo().isBlank()) {
                return campo;
            } else if (e.esquerda() instanceof Faixa faixa
                    && faixa.min() == null
                    && faixa.max() == null) {
                return simplificarClassico(e.direita());
            }
            return new E(simplificarClassico(e.esquerda()),
                    simplificarClassico(e.direita()));
        } else if (filtro instanceof Ou ou) {
            return new Ou(simplificarClassico(ou.esquerda()),
                    simplificarClassico(ou.direita()));
        }
        return filtro;
    }

    /*
     * DEPOIS: o case desenha o formato exato do nó que a regra intercepta.
     * A desconstrução e a checagem de tipo acontecem na própria assinatura do
     * padrão, e o when carrega só a condição de negócio.
     *
     * Repare em "Campo campo": dá pra desconstruir um lado e ficar com a
     * referência inteira do outro, sem precisar recriar o objeto na mão.
     *
     * Sem default: como Filtro é sealed, o compilador exige tratamento de todos
     * subtipo. Se amanhã entrar um record Nao(Filtro), o build quebra aqui.
     */
    public static Filtro simplificar(Filtro filtro) {
        return switch (filtro) {

            // "categoria=tenis E busca em branco" colapsa no campo
            case E(Campo campo, Texto(var termo)) when termo.isBlank() -> campo;
            case E(Texto(var termo), Campo campo) when termo.isBlank() -> campo;

            // faixa de preço sem min e sem max não filtra nada, então some
            case E(Faixa(var min, var max), Filtro outro)
                    when min == null && max == null -> simplificar(outro);
            case E(Filtro outro, Faixa(var min, var max))
                    when min == null && max == null -> simplificar(outro);

            // nó composto que sobrou: simplifica cada lado
            case E(Filtro esquerda, Filtro direita) ->
                    new E(simplificar(esquerda), simplificar(direita));
            case Ou(Filtro esquerda, Filtro direita) ->
                    new Ou(simplificar(esquerda), simplificar(direita));

            // folhas
            case Campo campo -> campo;
            case Texto texto -> texto;
            case Faixa faixa -> faixa;
        };
    }

    /*
     * Renderizador da árvore. Switch exaustivo sobre a interface sealed, sem
     * default. Concatenação de string é só pra demo ficar legível: em
     * produção isso pode virar bind parameter.
     */
    public static String paraSql(Filtro filtro) {
        return switch (filtro) {
            case Campo(var nome, var valor) -> nome + " = '" + valor + "'";
            case Texto(var termo) -> "descricao LIKE '%" + termo + "%'";
            case Faixa(var min, var max) -> "preco BETWEEN "
                    + (min == null ? 0 : min) + " AND "
                    + (max == null ? 999999 : max);
            case E(var esquerda, var direita) ->
                    "(" + paraSql(esquerda) + " AND " + paraSql(direita) + ")";
            case Ou(var esquerda, var direita) ->
                    "(" + paraSql(esquerda) + " OR " + paraSql(direita) + ")";
        };
    }
}

sealed interface Filtro permits Campo, Texto, Faixa, E, Ou {}

record Campo(String nome, String valor) implements Filtro {}

record Texto(String termo) implements Filtro {}

record Faixa(Integer min, Integer max) implements Filtro {}

record E(Filtro esquerda, Filtro direita) implements Filtro {}

record Ou(Filtro esquerda, Filtro direita) implements Filtro {}