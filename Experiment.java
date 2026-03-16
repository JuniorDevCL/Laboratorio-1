import edu.princeton.cs.algs4.StopwatchCPU;
import edu.princeton.cs.algs4.Out;
import java.util.*;

public class Experiment {

    private static final int[] EXPONENTES = {5, 6, 7, 8, 9, 10};
    private static final int NUM_INSTANCIAS = 100;

    public static void main(String[] args) {

        System.out.println("Iniciando experimento...");

        double[] promedios1 = new double[EXPONENTES.length];
        double[] promedios2 = new double[EXPONENTES.length];
        double[] promedios3 = new double[EXPONENTES.length];

        for (int idx = 0; idx < EXPONENTES.length; idx++) {
            int t = EXPONENTES[idx];
            int n = (int) Math.pow(2, t);
            System.out.println("Midiendo n = " + n + " (2^" + t + ")");

            // Repeticiones dinámicas según tamaño
            int repeticiones;
            if      (n <= 32)  repeticiones = 1000;
            else if (n <= 64)  repeticiones = 500;
            else if (n <= 128) repeticiones = 200;
            else if (n <= 256) repeticiones = 100;
            else if (n <= 512) repeticiones = 50;
            else               repeticiones = 10;

            long semilla = 42L * t;

            double[] tiempos1 = new double[NUM_INSTANCIAS];
            double[] tiempos2 = new double[NUM_INSTANCIAS];
            double[] tiempos3 = new double[NUM_INSTANCIAS];

            for (int i = 0; i < NUM_INSTANCIAS; i++) {
                long semillaInstancia = semilla + i;

                // Generar instancia ANTES de medir
                List<Integer> base = InstanceGenerator.generarColeccion(t, semillaInstancia);
                int k = InstanceGenerator.generarK(t, semillaInstancia);

                // --- Medir cuentaPares ---
                StopwatchCPU sw1 = new StopwatchCPU();
                for (int r = 0; r < repeticiones; r++)
                    Result.cuentaPares(n, new ArrayList<>(base), k);
                tiempos1[i] = (sw1.elapsedTime() * 1000.0) / repeticiones;

                // --- Medir cuentaPares2 ---
                StopwatchCPU sw2 = new StopwatchCPU();
                for (int r = 0; r < repeticiones; r++)
                    Result.cuentaPares2(n, new ArrayList<>(base), k);
                tiempos2[i] = (sw2.elapsedTime() * 1000.0) / repeticiones;

                // --- Medir cuentaPares3 ---
                StopwatchCPU sw3 = new StopwatchCPU();
                for (int r = 0; r < repeticiones; r++)
                    Result.cuentaPares3(n, new ArrayList<>(base), k);
                tiempos3[i] = (sw3.elapsedTime() * 1000.0) / repeticiones;
            }

            // Guardar promedio de este tamaño
            promedios1[idx] = Arrays.stream(tiempos1).average().orElse(0);
            promedios2[idx] = Arrays.stream(tiempos2).average().orElse(0);
            promedios3[idx] = Arrays.stream(tiempos3).average().orElse(0);

            escribirCSV(n, tiempos1, tiempos2, tiempos3);
        }

        escribirResumen(promedios1, promedios2, promedios3);
        System.out.println("Experimento finalizado. Archivos CSV generados.");
    }

    private static void escribirCSV(int n,
                                     double[] t1, double[] t2, double[] t3) {
        java.io.File carpeta = new java.io.File("resultados");
        if (!carpeta.exists()) carpeta.mkdirs();

        String nombreArchivo = "resultados/resultados_n" + n + ".csv";
        Out out = new Out(nombreArchivo);

        out.println("instancia;cuentaPares_ms;cuentaPares2_ms;cuentaPares3_ms");
        for (int i = 0; i < NUM_INSTANCIAS; i++) {
            out.println((i + 1) + ";" + t1[i] + ";" + t2[i] + ";" + t3[i]);
        }

        out.close();
        System.out.println("  -> " + nombreArchivo + " generado.");
    }

    private static void escribirResumen(double[] promedios1,
                                         double[] promedios2,
                                         double[] promedios3) {
        java.io.File carpeta = new java.io.File("resultados");
        if (!carpeta.exists()) carpeta.mkdirs();

        Out out = new Out("resultados/resumen_ratios.csv");
        out.println("t;n;prom_m1;prom_m2;prom_m3;ratio_m1;ratio_m2;ratio_m3;log2_m1;log2_m2;log2_m3");

        for (int i = 0; i < EXPONENTES.length; i++) {
            int n = (int) Math.pow(2, EXPONENTES[i]);

            String ratio1, ratio2, ratio3;
            String log1, log2s, log3;

            if (i == 0) {
                ratio1 = ratio2 = ratio3 = "-";
                log1   = log2s  = log3   = "-";
            } else {
                double r1 = promedios1[i] / promedios1[i - 1];
                double r2 = promedios2[i] / promedios2[i - 1];
                double r3 = promedios3[i] / promedios3[i - 1];

                ratio1 = String.format("%.4f", r1);
                ratio2 = String.format("%.4f", r2);
                ratio3 = String.format("%.4f", r3);

                log1  = String.format("%.4f", Math.log(r1) / Math.log(2));
                log2s = String.format("%.4f", Math.log(r2) / Math.log(2));
                log3  = String.format("%.4f", Math.log(r3) / Math.log(2));
            }

            out.println(
                EXPONENTES[i] + ";" + n + ";" +
                String.format("%.6f", promedios1[i]) + ";" +
                String.format("%.6f", promedios2[i]) + ";" +
                String.format("%.6f", promedios3[i]) + ";" +
                ratio1 + ";" + ratio2 + ";" + ratio3 + ";" +
                log1   + ";" + log2s  + ";" + log3
            );
        }

        out.close();
        System.out.println("  -> resultados/resumen_ratios.csv generado.");
    }
}