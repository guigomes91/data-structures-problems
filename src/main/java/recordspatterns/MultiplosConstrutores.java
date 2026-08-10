package recordspatterns;

import java.util.HashSet;
import java.util.Set;

/**
 * Definindo múltiplos construtores em um Record.
 */
public class MultiplosConstrutores {

    public record MelonRecord(String type, float weight) {

        // Constantes para valores padrão
        private static final String DEFAULT_MELON_TYPE = "Crenshaw";
        private static final float DEFAULT_MELON_WEIGHT = 1000;

        // Conjunto estático para rastreio
        private static final Set<String> registeredCountries = new HashSet<>();

        // 1. Construtor sem argumentos
        public MelonRecord() {
            this(DEFAULT_MELON_TYPE, DEFAULT_MELON_WEIGHT);
        }

        // 2. Construtor com apenas o tipo
        public MelonRecord(String type) {
            this(type, DEFAULT_MELON_WEIGHT);
        }

        // 3. Construtor com apenas o peso
        public MelonRecord(float weight) {
            this(DEFAULT_MELON_TYPE, weight);
        }

        // 4. Construtor com argumento extra que não é componente
        public MelonRecord(String type, float weight, String country) {
            this(type, weight); // Obrigatório chamar o canônico!
            registeredCountries.add(country);
            System.out.println("Melão registrado para o país: " + country);
        }
    }

    public static void main(String[] args) {
        // Usando o construtor padrão (canônico)
        MelonRecord m1 = new MelonRecord("Gac", 5000);

        // Usando o construtor sem argumentos
        MelonRecord mDefault = new MelonRecord();

        // Usando o construtor com argumento extra
        MelonRecord mWithCountry = new MelonRecord("Hami", 2500, "Brasil");

        System.out.println("Melão 1: " + m1);
        System.out.println("Melão Padrão: " + mDefault);
        System.out.println("Melão com País: " + mWithCountry);
    }
}