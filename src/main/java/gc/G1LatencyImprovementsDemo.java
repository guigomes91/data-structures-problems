package gc;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

public class G1LatencyImprovementsDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Inspeção de Latência do G1 Garbage Collector ---");

        // 1. Exibe os coletores ativos e o tempo acumulado de pausa
        imprimirMetricasGC("Estado Inicial");

        // 2. Simula uma carga de trabalho gerando pequenas coleções na Young Generation
        System.out.println("\n[Simulação] Gerando objetos para acionar coletas de baixa latência...");
        long inicio = System.currentTimeMillis();

        for (int i = 0; i < 20; i++) {
            List<byte[]> objetosTemporarios = new ArrayList<>();
            for (int j = 0; j < 1_000; j++) {
                objetosTemporarios.add(new byte[10 * 1024]); // ~10 KB por objeto
            }
            Thread.sleep(50);
        }

        long duracao = System.currentTimeMillis() - inicio;
        System.out.printf("[Simulação] Concluída em %d ms%n", duracao);

        // 3. Compara as métricas após a carga
        imprimirMetricasGC("Após Carga");
    }

    private static void imprimirMetricasGC(String etapa) {
        System.out.println("\n>> " + etapa);
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.printf("  %-25s | coletas: %4d | tempo acumulado: %5d ms%n",
                    gc.getName(), gc.getCollectionCount(), gc.getCollectionTime());
        }
    }
}