package tsp;

import java.io.*;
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
        InputStream inputStream = TSP.class.getClassLoader().getResourceAsStream(path);
        if (inputStream == null) {
            throw new IllegalArgumentException("File " + path + " not found!");
        }

        List<String> tokens = new ArrayList<>();
        String type = "", format = "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
            String section = "";
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.equals("EOF")) break;
                if (Character.isLetter(line.charAt(0))) {
                    String[] kv = line.split(":", 2);
                    String key = kv[0].trim();
                    String value = kv.length > 1 ? kv[1].trim() : "";
                    section = key;
                    if (key.equals("NAME")) name = value;
                    else if (key.equals("DIMENSION")) numberOfCities = Integer.parseInt(value);
                    else if (key.equals("EDGE_WEIGHT_TYPE")) type = value;
                    else if (key.equals("EDGE_WEIGHT_FORMAT")) format = value;
                } else if (section.equals("NODE_COORD_SECTION") || section.equals("EDGE_WEIGHT_SECTION")) {
                    for (String token : line.split("\\s+")) tokens.add(token);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        if (type.equals("EUC_2D")) {
            for (int i = 0; i < numberOfCities; i++) {
                cities.add(newCity(i, Double.parseDouble(tokens.get(3 * i + 1)),
                        Double.parseDouble(tokens.get(3 * i + 2))));
            }
        } else if (type.equals("EXPLICIT") && format.equals("FULL_MATRIX")) {
            distanceType = DistanceType.WEIGHTED;
            weights = new double[numberOfCities][numberOfCities];
            for (int i = 0; i < numberOfCities; i++) {
                for (int j = 0; j < numberOfCities; j++) {
                    weights[i][j] = Double.parseDouble(tokens.get(i * numberOfCities + j));
                }
                cities.add(newCity(i, 0, 0));
            }
        } else {
            throw new IllegalArgumentException("Unsupported format: " + type + " " + format);
        }
        start = cities.get(0); // izhodišče je vedno na indeksu 0
    }
    public int getMaxEvaluations() {
        return maxEvaluations;
    }

    public int getNumberOfEvaluations() {
        return numberOfEvaluations;
    }
    public double getControlDistance() {
        double distance = 0;
        for (int i = 0; i < numberOfCities; i++) {
            distance += calculateDistance(cities.get(i), cities.get((i + 1) % numberOfCities));
        }
        return distance;
    }



    /** Vrstni red obiskov: začne in konča se pri izhodišču (indeksi od 0). */
    public int[] getVisitOrder(Tour tour) {
        int[] order = new int[numberOfCities + 1];
        order[0] = start.index;
        for (int i = 0; i < tour.getPath().length; i++) order[i + 1] = tour.getPath()[i].index;
        order[numberOfCities] = start.index;
        return order;
    }
    private City newCity(int index, double x, double y) {
        City city = new City();
        city.index = index;
        city.x = x;
        city.y = y;
        return city;
    }
}
