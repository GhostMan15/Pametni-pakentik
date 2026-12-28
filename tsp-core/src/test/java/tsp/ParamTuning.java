package tsp;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

public class ParamTuning {

    private static final String[] INSTANCES = {"bays29", "eil101", "a280"};
    private static final int[] POP_SIZES = {50, 100, 200};
    private static final double[] CRS = {0.6, 0.8, 0.95};
    private static final double[] PMS = {0.05, 0.1, 0.3, 0.6};
    private static final int RUNS = 10;



    public static void main(String[] args) throws  IOException{
        System.out.println("instance;popSize;cr;pm;mean;best");
        String header = "instance;popSize;cr;pm;mean;best";
        List<String> bestRows = new ArrayList<>();
        bestRows.add(header);
        for (String instance : INSTANCES) {
            String winner = "";
            double winnerMean = Double.MAX_VALUE;
            for (int popSize : POP_SIZES) {
                for (double cr : CRS) {
                    for (double pm : PMS) {
                        DoubleSummaryStatistics stats = IntStream.range(0, RUNS)
                                .parallel()
                                .mapToDouble(run -> {
                                    RandomUtils.setSeed(1000 + run);
                                    TSP problem = new TSP(instance + ".tsp");
                                    return new GA(popSize, cr, pm).execute(problem).getDistance();
                                })
                                .summaryStatistics();
                        double mean = stats.getAverage();
                        double best = stats.getMin();
                        String row = String.format(Locale.US, "%s;%d;%.2f;%.2f;%.1f;%.0f",
                                instance, popSize, cr, pm, mean, best);
                        System.out.println(row);
                        if (mean < winnerMean) {
                            winnerMean = mean;
                            winner = row;
                        }
                    }
                }
            }
            System.out.println("BEST " + winner);
            bestRows.add(winner);
            Files.write(Path.of("tuning_best.csv"), bestRows);
        }
    }
}