package tsp;


import java.util.ArrayList;
import java.util.function.Consumer;

public class GA {

    int popSize;
    double cr; //crossover probability
    double pm; //mutation probability

    ArrayList<TSP.Tour> population;
    ArrayList<TSP.Tour> offspring;

    public GA(int popSize, double cr, double pm) {
        this.popSize = popSize;
        this.cr = cr;
        this.pm = pm;
    }

    public TSP.Tour execute(TSP problem) {
        return execute(problem, null);
    }

    public TSP.Tour execute(TSP problem, Consumer<TSP.Tour> onBest) {
        population = new ArrayList<>();
        offspring = new ArrayList<>();
        TSP.Tour best = null;


        for (int i = 0; i < popSize; i++) {
            TSP.Tour newTour = problem.generateTour();
            problem.evaluate(newTour);
            population.add(newTour);
            if (best == null || newTour.getDistance() < best.getDistance()) {
                best = newTour.clone();

                if (onBest != null) onBest.accept(best.clone());
            }
        }

        while (problem.getNumberOfEvaluations() < problem.getMaxEvaluations()) {

            //elitizem - poišči najboljšega in ga dodaj v offspring in obvezno uporabi clone()
            offspring.add(best.clone());
            //
            while (offspring.size() < popSize) {
                TSP.Tour parent1 = tournamentSelection();
                TSP.Tour parent2 = tournamentSelection();

                while (parent1 == parent2) parent2 = tournamentSelection();


                if (RandomUtils.nextDouble() < cr) {
                    TSP.Tour[] children = pmx(problem, parent1, parent2);
                    offspring.add(children[0]);
                    if (offspring.size() < popSize) {
                        offspring.add(children[1]);
                    }
                } else {
                    offspring.add(parent1.clone());
                    if (offspring.size() < popSize) {
                        offspring.add(parent2.clone());
                    }
                }
            }
            //od 1 naprej elite ne mutiramo
            for (int i = 1; i < offspring.size(); i++) {
                if (RandomUtils.nextDouble() < pm) {
                    swapMutation(offspring.get(i));
                }
            }
            //overdnotimo samo tiste, ki so se spremenili (mutirani in križani potomci)
            for (TSP.Tour off : offspring) {
                problem.evaluate(off);
                if (off.getDistance() < best.getDistance()) {
                    best = off.clone();
                    if (onBest != null) onBest.accept(best.clone());
                }
            }

            population = new ArrayList<>(offspring);
            offspring.clear();
        }
        return best;
    }

    private void swapMutation(TSP.Tour off) {
        TSP.City[] path = off.getPath();
        int i = RandomUtils.nextInt(path.length);
        int j = RandomUtils.nextInt(path.length - 1);
        if (j >= i) j++; // dve različni mesti
        TSP.City tmp = path[i];
        off.setCity(i, path[j]);
        off.setCity(j, tmp);
    }
    private TSP.Tour pmxChild(TSP problem, TSP.Tour donor, TSP.Tour other, int from, int to){
        TSP.City[] d = donor.getPath(), o = other.getPath();
        TSP.City[] mapping = new TSP.City[d.length + 1];
        for(int i = from; i <= to; i++){
            mapping[d[i].index] = o[i];
        }
        TSP.Tour child = problem.new Tour(d.length);
        for(int i = 0; i < d.length; i++){
            TSP.City city = d[i];
            if(i < from || i > to){
                city = o[i];
                while (mapping[city.index] != null){
                    city = mapping[city.index];
                }
            }
            child.setCity(i,city);
        }
        return child;
    }

    private TSP.Tour[] pmx(TSP problem, TSP.Tour parent1, TSP.Tour parent2) {
        int length = parent1.getPath().length;
        int a = RandomUtils.nextInt(length);
        int b = RandomUtils.nextInt(length);
        int from = Math.min(a, b), to = Math.max(a, b);


        return new TSP.Tour[]{
                pmxChild(problem,parent1,parent2,from,to),
                pmxChild(problem,parent2,parent1,from,to)
        };
    }



    private TSP.Tour tournamentSelection() {
        int i = RandomUtils.nextInt(population.size());
        int j = RandomUtils.nextInt(population.size() - 1);
        if (j >= i) j++; // dva različna osebka
        TSP.Tour first = population.get(i), second = population.get(j);
        return first.getDistance() < second.getDistance() ? first : second;
    }


}


