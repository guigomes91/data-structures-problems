package gc;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

public class G1ThreeInOneDemo {

    public static void main(String[] args) throws InterruptedException {
        Runtime runtime = Runtime.getRuntime();
        footprint("Inicial", runtime);

        long inicio = System.currentTimeMillis();
        for (int i = 0; i < 30; i++) {
            List<byte[]> buffers = new ArrayList<>();
            for (int j = 0; j < 40; j++) {
                buffers.add(new byte[256 * 1024]);
            }
            buffers.clear();
            Thread.sleep(15);
        }
        System.out.println("Processamento: " + (System.currentTimeMillis() - inicio) + " ms");

        latencia();

        System.gc();
        Thread.sleep(200);
        footprint("Pós-GC", runtime);
    }

    private static void footprint(String momento, Runtime rt) {
        long mb = 1024 * 1024;
        long total = rt.totalMemory() / mb;
        long livre = rt.freeMemory() / mb;
        System.out.printf("[%s] Usado: %d MB | Reservado: %d MB | Máx: %d MB%n",
                momento, total - livre, total, rt.maxMemory() / mb);
    }

    private static void latencia() {
        ManagementFactory.getGarbageCollectorMXBeans().forEach(gc ->
                System.out.printf("%s: %d coletas | %d ms em GC%n",
                        gc.getName(), gc.getCollectionCount(), gc.getCollectionTime()));
    }
}