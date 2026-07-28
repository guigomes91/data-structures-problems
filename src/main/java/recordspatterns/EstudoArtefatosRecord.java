package recordspatterns;

public class EstudoArtefatosRecord {

    public record ProductRecord(String name, double price) {

        // 1. Campos estáticos (Constantes)
        private static final double TAX_RATE = 0.15;
        private static final String CURRENCY = "R$";

        // 2. Método estático (Factory Method)
        public static ProductRecord createFreeSample(String name) {
            return new ProductRecord(name + " (Amostra)", 0.0);
        }

        // 3. Método de instância para comportamento adicional
        public String getFormattedPrice() {
            return CURRENCY + " " + String.format("%.2f", price);
        }

        // 4. Método de instância com cálculo
        public double getPriceWithTax() {
            return price * (1 + TAX_RATE);
        }

        // 5. Classe aninhada estática para lógica auxiliar
        public static class PriceCalculator {
            public static double calculateDiscount(ProductRecord p, double percent) {
                return p.price() * (percent / 100);
            }
        }
    }

    public static void main(String[] args) {
        // Uso do método de fábrica
        ProductRecord sample = ProductRecord.createFreeSample("Café");

        // Uso de um Record normal com métodos extras
        ProductRecord smartphone = new ProductRecord("Smartphone", 2500.0);

        System.out.println("Produto: " + smartphone.name());
        System.out.println("Preço Original: " + smartphone.getFormattedPrice()); // Método de instância
        System.out.println("Com Imposto: " + smartphone.getPriceWithTax());    // Método de cálculo

        // Chamada de método em classe aninhada estática
        double discount = ProductRecord.PriceCalculator.calculateDiscount(smartphone, 10);
        System.out.println("Desconto de 10%: " + discount);

        System.out.println("Amostra grátis: " + sample);
    }
}
