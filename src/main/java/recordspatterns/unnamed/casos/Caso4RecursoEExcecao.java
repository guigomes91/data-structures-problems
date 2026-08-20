package recordspatterns.unnamed.casos;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Caso 4: recurso aberto so pelo escopo e excecao capturada so pra metrica.
 */
public class Caso4RecursoEExcecao {

    /**
     * Escopo de correlacao no estilo MDC.putCloseable do SLF4J:
     * a variavel nunca e lida, o que importa e o close() no fim do bloco.
     */
    static final class EscopoCorrelacao implements AutoCloseable {

        private static final ThreadLocal<String> ATUAL = new ThreadLocal<>();

        static EscopoCorrelacao abrir(String correlationId) {
            ATUAL.set(correlationId);
            return new EscopoCorrelacao();
        }

        static String atual() {
            return ATUAL.get();
        }

        @Override
        public void close() {
            ATUAL.remove();
        }
    }

    static final Map<String, Integer> METRICAS = new ConcurrentHashMap<>();

    static void incrementar(String metrica) {
        METRICAS.merge(metrica, 1, Integer::sum);
    }

    /** Antes: variavel de recurso e variavel de excecao que ninguem le. */
    static void antes(String correlationId, String dataDoPayload) {
        try (var escopo = EscopoCorrelacao.abrir(correlationId)) {
            processar(dataDoPayload);
        } catch (DateTimeParseException erro) {
            incrementar("payload.data_invalida");
        }
    }

    /** Depois: o _ resolve os dois de uma vez. */
    static void depois(String correlationId, String dataDoPayload) {
        try (var _ = EscopoCorrelacao.abrir(correlationId)) {
            processar(dataDoPayload);
        } catch (DateTimeParseException _) {
            incrementar("payload.data_invalida");
        }
    }

    static void processar(String dataDoPayload) {
        LocalDate data = LocalDate.parse(dataDoPayload);
        System.out.println("[" + EscopoCorrelacao.atual() + "] liquidacao prevista para " + data);
    }

    public static void main(String[] args) {
        depois("corr-001", "2026-08-20");
        depois("corr-002", "20/08/2026");
        System.out.println("metricas = " + METRICAS);
        System.out.println("escopo apos o try = " + EscopoCorrelacao.atual());
    }
}
