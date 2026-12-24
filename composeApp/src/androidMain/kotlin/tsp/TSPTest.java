package tsp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TSPTest {

    private static final String TEAM = "ImeEkipe"; // TODO ime ekipe brez šumnikov

    private static final String[] INSTANCES = {"bays29", "eil101", "a280", "pr1002", "dca1389"};
    private static final int[] CONTROL = {5752, 2062, 2808, 349403, 58163}; // kontrolni krog

    private static final int RUNS = 30;
    private static final int POP_SIZE = 100;
    private static final double CR = 0.8;
    private static final double PM = 0.1;

    public static void main(String[] args) throws IOException {
        // Med testiranjem zakomentiraj (privzeto seme 123), za poskus pusti vključeno.
        RandomUtils.setSeedFromTime();
        System.out.println("Seme: " + RandomUtils.getSeed());

        // najprej preveri branje in razdalje za vseh pet problemov
        for (int p = 0; p < INSTANCES.length; p++) {
            double control = new TSP(INSTANCES[p] + ".tsp").getControlDistance();
            if (control != CONTROL[p]) {
                throw new IllegalStateException(INSTANCES[p] + ": kontrolni krog " + control
                        + ", pričakovano " + CONTROL[p]);
            }
            System.out.println(INSTANCES[p] + ": kontrolni krog OK (" + CONTROL[p] + ")");
        }

        Path results = Files.createDirectories(Path.of("results"));
        for (String instance : INSTANCES) {
            List<String> lines = new ArrayList<>();
            for (int run = 1; run <= RUNS; run++) {
                // nov objekt: števec ovrednotenj začne z 0, maxFes = 1000 * d
                TSP problem = new TSP(instance + ".tsp");
                TSP.Tour best = new GA(POP_SIZE, CR, PM).execute(problem);
                lines.add(String.format(Locale.US, "%.0f", best.getDistance()));
                System.out.println(instance + " " + run + "/" + RUNS + ": " + lines.get(run - 1)
                        + " (FES " + problem.getNumberOfEvaluations() + ")");
            }
            Files.write(results.resolve(TEAM + "_" + instance + ".txt"), lines);
        }
    }
}