package tsp;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class TSP {

    enum DistanceType {EUCLIDEAN, WEIGHTED}

    public class City {
        public int index;
        public double x, y;
    }

    public class Tour {

        double distance;
        int dimension;
        City[] path;

        public Tour(Tour tour) {
            distance = tour.distance;
            dimension = tour.dimension;
            path = tour.path.clone();
        }

        public Tour(int dimension) {
            this.dimension = dimension;
            path = new City[dimension];
            distance = Double.MAX_VALUE;
        }

        public Tour clone() {
            return new Tour(this);
        }

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public City[] getPath() {
            return path;
        }

        public void setPath(City[] path) {
            this.path = path.clone();
        }

        public void setCity(int index, City city) {
            path[index] = city;
            distance = Double.MAX_VALUE;
        }

    }

    String name;
    City start;
    List<City> cities = new ArrayList<>();
    int numberOfCities;
    double[][] weights;
    DistanceType distanceType = DistanceType.EUCLIDEAN;
    int numberOfEvaluations, maxEvaluations;


    public TSP(String path) {
        loadData(path);
        numberOfEvaluations = 0;
        this.maxEvaluations = 1000 * numberOfCities;
    }
    //MAtrika razdalj / casov med postanki
    public TSP(double[][] matrix, int maxEvaluations){
        weights = matrix;
        numberOfCities = matrix.length;
        distanceType = DistanceType.WEIGHTED;
        for(int i = 0; i < numberOfCities; i++){
            cities.add(newCity(i,0,0));
        }
        start = cities.get(0);
        this.maxEvaluations = maxEvaluations;

    }
    public TSP(String path, int maxEvaluations) {
        loadData(path);
        numberOfEvaluations = 0;
        this.maxEvaluations = maxEvaluations;
    }
    public void evaluate(Tour tour) {
        City[] path = tour.getPath();
        City previous = start;
        double distance = 0;
        for (City city: path) {
          distance += calculateDistance(previous,city);
          previous = city;
        }
        distance += calculateDistance(previous, start);
        tour.setDistance(distance);
        numberOfEvaluations++;
    }

    private double calculateDistance(City from, City to) {
        switch (distanceType) {
            case EUCLIDEAN:
                double dx = from.x - to.x, dy = from.y -to.y;
                return Math.round(Math.sqrt(dx*dx + dy*dy));
            case WEIGHTED:
                return weights[from.index][to.index];
            default:
                return Double.MAX_VALUE;
        }
    }

    public Tour generateTour() {
        Tour tour = new Tour(numberOfCities - 1);
        City[] path = tour.getPath();
        for(int i = 0; i < path.length; i++){
            path[i] = cities.get(i+1);
        }
        for (int i = path.length - 1; i > 0; i--){
            int j = RandomUtils.nextInt(i + 1);
            City tmp = path[i];
            path[i] = path[j];
            path[j] = tmp;
        }
        return tour;
    }

    private void loadData(String path) {
        //TODO set starting city, which is always at index 0

        InputStream inputStream = TSP.class.getClassLoader().getResourceAsStream(path);
        if(inputStream == null) {
            System.err.println("File "+path+" not found!");
            return;
        }

        List<String> lines = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {

            String line = br.readLine();
            while (line != null) {
                lines.add(line);
               line = br.readLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(lines);
        //TODO parse data
    }

    public int getMaxEvaluations() {
        return maxEvaluations;
    }

    public int getNumberOfEvaluations() {
        return numberOfEvaluations;
    }
    private City newCity(int index, double x, double y) {
        City city = new City();
        city.index = index;
        city.x = x;
        city.y = y;
        return city;
    }
}
