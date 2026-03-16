import edu.princeton.cs.algs4.StdRandom;
import java.util.*;

public class InstanceGenerator {

    public static List<Integer> generarColeccion(int t, long semilla) {
        int n = (int) Math.pow(2, t);
        int max = (int) Math.pow(2, t + 2);

        StdRandom.setSeed(semilla);

        Set<Integer> conjunto = new LinkedHashSet<>();
        while (conjunto.size() < n) {
            conjunto.add(StdRandom.uniformInt(0, max + 1));
        }

        return new ArrayList<>(conjunto);
    }

    public static int generarK(int t, long semillaInstancia) {
        int maxK = (int) Math.pow(2, t - 2);
        // semilla única por instancia, no solo por tamaño
        StdRandom.setSeed(semillaInstancia * 31L + 7L);
        return StdRandom.uniformInt(1, maxK + 1);
    }
}