import java.util.*;

//Compresor LZW (Lempel-Ziv-Welch)

public class LZW {

    // ─── COMPRESIÓN ────────────────────────────────────────────────

    public static List<Integer> compress(String input) {
        // inicializar diccionario con los 256 caracteres ASCII
        Map<String, Integer> dict = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dict.put(String.valueOf((char) i), i);
        }

        List<Integer> output = new ArrayList<>();
        String current = "";

        for (char c : input.toCharArray()) {
            String next = current + c;

            if (dict.containsKey(next)) {
                // la secuencia ya esta en el diccionario. seguir acumulando
                current = next;
            } else {
                // codigo de la secuencia actual
                output.add(dict.get(current));

                // agregar la nueva secuencia al diccionario
                dict.put(next, dict.size());

                // reiniciar con el caracter actual
                current = String.valueOf(c);
            }
        }

        // emitir el ultimo codigo pendiente
        if (!current.isEmpty()) {
            output.add(dict.get(current));
        }

        return output;
    }

    // ─── DESCOMPRESIÓN ─────────────────────────────────────────────

    public static String decompress(List<Integer> codes) {
        // inicializar diccionario inverso con los 256 caracteres ASCII
        Map<Integer, String> dict = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dict.put(i, String.valueOf((char) i));
        }

        StringBuilder output = new StringBuilder();

        // el primer código siempre existe directamente
        String current = dict.get(codes.get(0));
        output.append(current);

        for (int i = 1; i < codes.size(); i++) {
            int code = codes.get(i);
            String entry;

            if (dict.containsKey(code)) {
                entry = dict.get(code);
            } else if (code == dict.size()) {
                // caso especial: el codigo aún no está en el diccionario
                // Ocurre cuando el compresor acaba de agregarlo
                entry = current + current.charAt(0);
            } else {
                throw new IllegalArgumentException("Código inválido: " + code);
            }

            output.append(entry);

            // reconstruir el diccionario igual que hizo el compresor
            dict.put(dict.size(), current + entry.charAt(0));

            current = entry;
        }

        return output.toString();
    }

    // ─── DEMO ──────────────────────────────────────────────────────

    public static void main(String[] args) {
        String[] ejemplos = {
            "ABABABAB",
            "TOBEORNOTTOBEORTOBEORNOT",
            "aaaaaaaaaaaa",
            "Hola mundo, hola mundo, hola mundo!"
        };

        for (String original : ejemplos) {
            List<Integer> comprimido = compress(original);
            String recuperado = decompress(comprimido);

            int bytesOriginal = original.length();
            int bytesComprimido = comprimido.size() * 2;

            System.out.println("─".repeat(50));
            System.out.println("Original   : " + original);
            System.out.println("Códigos    : " + comprimido);
            System.out.println("Recuperado : " + recuperado);
            System.out.printf ("Compresión : %d bytes → %d bytes (%.0f%%)%n",
                bytesOriginal, bytesComprimido,
                100.0 * bytesComprimido / bytesOriginal);
            System.out.println("OK         : " + original.equals(recuperado));
        }
    }
}