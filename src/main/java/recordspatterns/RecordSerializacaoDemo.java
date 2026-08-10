package recordspatterns;

import java.io.*;
import java.util.Objects;

/**
 * Demo: Serialização segura com Records (JDK 16+)
 *
 * Três experimentos:
 *   1. Classe comum: desserialização PULA o construtor e aceita estado inválido
 *   2. Record: desserialização SEMPRE passa pelo construtor canônico e rejeita o stream adulterado
 *   3. Bônus: padrão de proxy de serialização (writeReplace/readResolve) protegendo código legado
 *
 * Nota: usamos long (valor em centavos) em vez de BigDecimal para facilitar a
 * adulteração dos bytes na demo. Com BigDecimal o comportamento do construtor
 * é exatamente o mesmo; só o formato binário do stream é mais complexo.
 *
 * Rodar no IntelliJ: Run 'RecordSerializacaoDemo.main()'
 * Ou no terminal:    java RecordSerializacaoDemo.java
 */
public class RecordSerializacaoDemo {

    static class PagamentoLegado implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private final String id;
        private final long valorEmCentavos;

        PagamentoLegado(String id, long valorEmCentavos) {
            System.out.println("      [construtor de PagamentoLegado chamado]");
            this.id = Objects.requireNonNull(id);
            if (valorEmCentavos <= 0) {
                throw new IllegalArgumentException("valor inválido: " + valorEmCentavos);
            }
            this.valorEmCentavos = valorEmCentavos;
        }

        @Override
        public String toString() {
            return "PagamentoLegado[id=%s, valorEmCentavos=%d]".formatted(id, valorEmCentavos);
        }
    }

    record Pagamento(String id, long valorEmCentavos) implements Serializable {
        Pagamento {
            System.out.println("      [construtor canônico de Pagamento chamado]");
            Objects.requireNonNull(id);
            if (valorEmCentavos <= 0) {
                throw new IllegalArgumentException("valor inválido: " + valorEmCentavos);
            }
        }
    }


    // legado protegido pelo padrão de proxy de serialização
    // A classe antiga viaja pela rede/disco COMO um record.
    static class PagamentoLegadoProtegido implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private final String id;
        private final long valorEmCentavos;

        PagamentoLegadoProtegido(String id, long valorEmCentavos) {
            this.id = Objects.requireNonNull(id);
            if (valorEmCentavos <= 0) {
                throw new IllegalArgumentException("valor inválido: " + valorEmCentavos);
            }
            this.valorEmCentavos = valorEmCentavos;
        }

        // Na serialização, quem vai pro stream é o record (o proxy)
        @Serial
        private Object writeReplace() {
            return new Proxy(id, valorEmCentavos);
        }

        // Se alguém forjar um stream com a classe original, rejeitamos
        @Serial
        private void readObject(ObjectInputStream in) throws InvalidObjectException {
            throw new InvalidObjectException("use o proxy de serialização");
        }

        record Proxy(String id, long valorEmCentavos) implements Serializable {
            Proxy {
                Objects.requireNonNull(id);
                if (valorEmCentavos <= 0) {
                    throw new IllegalArgumentException("valor inválido: " + valorEmCentavos);
                }
            }

            // Na desserialização, o proxy reconstrói a classe original
            // (passando pelo construtor dela, com validação)
            @Serial
            private Object readResolve() {
                return new PagamentoLegadoProtegido(id, valorEmCentavos);
            }
        }

        @Override
        public String toString() {
            return "PagamentoLegadoProtegido[id=%s, valorEmCentavos=%d]".formatted(id, valorEmCentavos);
        }
    }

    static byte[] serializar(Object obj) throws IOException {
        var baos = new ByteArrayOutputStream();
        try (var oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    static Object desserializar(byte[] bytes) throws IOException, ClassNotFoundException {
        try (var ois = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return ois.readObject();
        }
    }

    /**
     * Simula o ataque: localiza os 8 bytes (big-endian) do long original
     * dentro do stream e troca pelo valor adulterado.
     */
    static byte[] adulterarValor(byte[] stream, long original, long adulterado) {
        byte[] alvo = longParaBytes(original);
        byte[] novo = longParaBytes(adulterado);
        for (int i = 0; i <= stream.length - 8; i++) {
            boolean achou = true;
            for (int j = 0; j < 8; j++) {
                if (stream[i + j] != alvo[j]) { achou = false; break; }
            }
            if (achou) {
                byte[] copia = stream.clone();
                System.arraycopy(novo, 0, copia, i, 8);
                System.out.println("      [stream adulterado no offset " + i
                        + ": " + original + " -> " + adulterado + "]");
                return copia;
            }
        }
        throw new IllegalStateException("valor não encontrado no stream");
    }

    static byte[] longParaBytes(long v) {
        byte[] b = new byte[8];
        for (int i = 7; i >= 0; i--) { b[i] = (byte) v; v >>= 8; }
        return b;
    }

    public static void main(String[] args) throws Exception {

        System.out.println("=== 1. CLASSE COMUM: um buraco ===\n");

        System.out.println("   Criando PagamentoLegado(\"pix-001\", 50000):");
        var legado = new PagamentoLegado("pix-001", 50_000);

        byte[] streamLegado = serializar(legado);
        System.out.println("\n   Desserializando o stream ÍNTEGRO:");
        var legadoDeVolta = desserializar(streamLegado);
        System.out.println("      -> " + legadoDeVolta);
        System.out.println("      (viu algum print do construtor? Pois é. Ele foi PULADO)");

        System.out.println("\n   Agora adulterando o stream (50000 -> -50000):");
        byte[] streamAdulterado = adulterarValor(streamLegado, 50_000, -50_000);
        var invalido = desserializar(streamAdulterado);
        System.out.println("      -> " + invalido);
        System.out.println("      OBJETO INVÁLIDO DENTRO DO SISTEMA. Nenhum erro.");

        System.out.println("\n=== 2. RECORD: o construtor sempre roda ===\n");

        System.out.println("   Criando Pagamento(\"pix-002\", 50000):");
        var pagamento = new Pagamento("pix-002", 50_000);

        byte[] streamRecord = serializar(pagamento);
        System.out.println("\n   Desserializando o stream ÍNTEGRO:");
        var recordDeVolta = desserializar(streamRecord);
        System.out.println("      -> " + recordDeVolta);
        System.out.println("      (o construtor canônico RODOU na desserialização)");

        System.out.println("\n   Agora adulterando o stream (50000 -> -50000):");
        byte[] streamRecordAdulterado = adulterarValor(streamRecord, 50_000, -50_000);
        try {
            desserializar(streamRecordAdulterado);
        } catch (InvalidObjectException e) {
            System.out.println("      -> InvalidObjectException: " + e.getCause());
            System.out.println("      ESTADO INVÁLIDO NÃO VIRA OBJETO. 🛡️");
        }

        System.out.println("\n=== 3. BÔNUS: legado protegido por proxy (writeReplace/readResolve) ===\n");

        var protegido = new PagamentoLegadoProtegido("pix-003", 50_000);
        byte[] streamProxy = serializar(protegido);

        System.out.println("   Desserializando o stream ÍNTEGRO:");
        System.out.println("      -> " + desserializar(streamProxy));

        System.out.println("\n   Adulterando o stream do proxy (50000 -> -50000):");
        byte[] streamProxyAdulterado = adulterarValor(streamProxy, 50_000, -50_000);
        try {
            desserializar(streamProxyAdulterado);
        } catch (InvalidObjectException e) {
            System.out.println("      -> InvalidObjectException: " + e.getCause());
            System.out.println("      A classe LEGADA ganhou a mesma proteção, sem reescrever o sistema.");
        }
    }
}
