package semester1.practice11.homework;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;

abstract class Transport {
    private final String name;
    private final double speedKmH;

    public Transport(String name, double speedKmH) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Назва транспорту не може бути порожньою.");
        }
        if (speedKmH <= 0) {
            throw new IllegalArgumentException("Швидкість має бути більшою за нуль.");
        }
        this.name = name;
        this.speedKmH = speedKmH;
    }

    public String getName() {
        return name;
    }

    public double getSpeedKmH() {
        return speedKmH;
    }

    public double calculateTimeHours(int distanceKm) {
        return distanceKm / speedKmH;
    }

    public abstract double calculateCostUah(int distanceKm);
}

class Bus extends Transport {
    public Bus() {
        super("Bus", 80.0);
    }

    @Override
    public double calculateCostUah(int distanceKm) {
        return distanceKm * 2.5;
    }
}

class Train extends Transport {
    public Train() {
        super("Train", 100.0);
    }

    @Override
    public double calculateCostUah(int distanceKm) {
        return distanceKm * 1.8 + 150.0;
    }
}

class DeliveryTruck extends Transport {
    public DeliveryTruck() {
        super("DeliveryTruck", 70.0);
    }

    @Override
    public double calculateCostUah(int distanceKm) {
        return distanceKm * 4.0 + 300.0;
    }
}

class TripOrder {
    private final String orderId;
    private final String fromCity;
    private final String toCity;
    private final Transport transport;

    public TripOrder(String orderId, String fromCity, String toCity, Transport transport) {
        if (orderId == null || orderId.isBlank()
                || fromCity == null || fromCity.isBlank()
                || toCity == null || toCity.isBlank()
                || transport == null) {
            throw new IllegalArgumentException("Дані заявки мають бути заповнені.");
        }
        this.orderId = orderId;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.transport = transport;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getFromCity() {
        return fromCity;
    }

    public String getToCity() {
        return toCity;
    }

    public Transport getTransport() {
        return transport;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof TripOrder)) return false;
        TripOrder other = (TripOrder) obj;
        return Objects.equals(orderId, other.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }
}

class RouteDispatcher {
    private final ArrayList<String> cities;
    private final int[][] distances;
    private final HashSet<String> closedCities;
    private final ArrayList<TripOrder> orders;

    public RouteDispatcher(ArrayList<String> cities, int[][] distances,
                           HashSet<String> closedCities) {
        if (cities == null || distances == null || closedCities == null) {
            throw new IllegalArgumentException("Вхідні дані не можуть бути null.");
        }
        if (distances.length != cities.size()) {
            throw new IllegalArgumentException("Розмір матриці має відповідати кількості міст.");
        }
        for (int[] row : distances) {
            if (row == null || row.length != cities.size()) {
                throw new IllegalArgumentException("Матриця відстаней має бути квадратною.");
            }
        }

        this.cities = new ArrayList<>(cities);
        this.distances = new int[distances.length][];
        for (int i = 0; i < distances.length; i++) {
            this.distances[i] = Arrays.copyOf(distances[i], distances[i].length);
        }
        this.closedCities = new HashSet<>(closedCities);
        this.orders = new ArrayList<>();
    }

    public void addOrder(TripOrder order) {
        if (order != null) {
            orders.add(order);
        }
    }

    public int getDistance(String from, String to) {
        int fromIndex = cities.indexOf(from);
        int toIndex = cities.indexOf(to);
        if (fromIndex == -1 || toIndex == -1) {
            return 0;
        }
        return distances[fromIndex][toIndex];
    }

    public HashSet<String> getDirectNeighbors(String city) {
        HashSet<String> neighbors = new HashSet<>();
        int cityIndex = cities.indexOf(city);
        if (cityIndex == -1) {
            return neighbors;
        }

        for (int i = 0; i < distances[cityIndex].length; i++) {
            if (distances[cityIndex][i] > 0) {
                neighbors.add(cities.get(i));
            }
        }
        return neighbors;
    }

    public HashSet<String> getCommonNeighbors(String cityA, String cityB) {
        HashSet<String> result = getDirectNeighbors(cityA);
        result.retainAll(getDirectNeighbors(cityB));
        return result;
    }

    public HashSet<String> getExclusiveNeighbors(String cityA, String cityB) {
        HashSet<String> result = getDirectNeighbors(cityA);
        result.removeAll(getDirectNeighbors(cityB));
        return result;
    }

    public int filterInvalidOrders() {
        HashSet<String> seenIds = new HashSet<>();
        Iterator<TripOrder> iterator = orders.iterator();
        int removed = 0;

        while (iterator.hasNext()) {
            TripOrder order = iterator.next();
            String route = order.getFromCity() + " -> " + order.getToCity();

            if (!seenIds.add(order.getOrderId())) {
                System.out.printf("  ❌ [ДУБЛІКАТ]       %s (%s) — видалено!%n",
                        order.getOrderId(), route);
                iterator.remove();
                removed++;
            } else if (closedCities.contains(order.getFromCity())
                    || closedCities.contains(order.getToCity())) {
                System.out.printf("  ❌ [МІСТО ЗАКРИТЕ]  %s (%s) — видалено!%n",
                        order.getOrderId(), route);
                iterator.remove();
                removed++;
            } else if (getDistance(order.getFromCity(), order.getToCity()) <= 0) {
                System.out.printf("  ❌ [НЕМАЄ ДОРОГИ]   %s (%s) — видалено!%n",
                        order.getOrderId(), route);
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public void printReport() {
        int totalDistance = 0;
        double totalCost = 0.0;

        System.out.println("\n--- 3. Схвалені рейси (залишилось " + orders.size() + ") ---");
        for (TripOrder order : orders) {
            int distance = getDistance(order.getFromCity(), order.getToCity());
            Transport transport = order.getTransport();
            double time = transport.calculateTimeHours(distance);
            double cost = transport.calculateCostUah(distance);
            totalDistance += distance;
            totalCost += cost;

            System.out.printf("  ✅ %-5s | %-5s -> %-7s | %3d км | %-13s | Час: %4.2f год | Вартість: %7.2f грн%n",
                    order.getOrderId(), order.getFromCity(), order.getToCity(),
                    distance, transport.getName(), time, cost);
        }

        System.out.println("\n--- Підсумок ---");
        System.out.printf("Видалено заявок: %d | Схвалено: %d%n", lastRemoved, orders.size());
        System.out.printf("Загальна відстань: %d км | Загальна вартість перевезень: %.2f грн%n",
                totalDistance, totalCost);
        System.out.println("=================================================================================");
    }

    private int lastRemoved;

    public void runFilteringAndReport() {
        lastRemoved = filterInvalidOrders();
        printReport();
    }

    public HashSet<String> getClosedCitiesCopy() {
        return new HashSet<>(closedCities);
    }
}

public class Task4MatrixAndCityNetwork {
    public static void main(String[] args) {
        ArrayList<String> cities = new ArrayList<>(Arrays.asList(
                "Київ", "Львів", "Одеса", "Дніпро"));

        int[][] distances = {
                {0, 540, 480, 450},
                {540, 0, 790, 0},
                {480, 790, 0, 460},
                {450, 0, 460, 0}
        };

        HashSet<String> closedCities = new HashSet<>(Arrays.asList("Одеса"));
        RouteDispatcher dispatcher = new RouteDispatcher(cities, distances, closedCities);

        System.out.println("================ 🚚 ЛОГІСТИЧНИЙ ДИСПЕТЧЕР: МАТРИЦЯ ТА МЕРЕЖА 🚚 ================");
        System.out.println("--- 1. Аналіз мережі доріг (2D-масив -> HashSet) ---");

        HashSet<String> kyivNeighbors = dispatcher.getDirectNeighbors("Київ");
        HashSet<String> lvivNeighbors = dispatcher.getDirectNeighbors("Львів");
        System.out.println("  Прямі сусіди міста Київ [" + kyivNeighbors.size() + "]:   " + kyivNeighbors);
        System.out.println("  Прямі сусіди міста Львів [" + lvivNeighbors.size() + "]:  " + lvivNeighbors);
        System.out.println("  Спільні сусіди Київ ∩ Львів:   "
                + dispatcher.getCommonNeighbors("Київ", "Львів"));
        System.out.println("  Тільки з Києва (Київ \\ Львів): "
                + dispatcher.getExclusiveNeighbors("Київ", "Львів"));

        dispatcher.addOrder(new TripOrder("ORD-1", "Київ", "Львів", new Train()));
        dispatcher.addOrder(new TripOrder("ORD-1", "Київ", "Львів", new Bus()));
        dispatcher.addOrder(new TripOrder("ORD-2", "Київ", "Одеса", new Bus()));
        dispatcher.addOrder(new TripOrder("ORD-3", "Львів", "Дніпро", new DeliveryTruck()));
        dispatcher.addOrder(new TripOrder("ORD-4", "Київ", "Дніпро", new DeliveryTruck()));

        System.out.println("\n--- 2. Фільтрація заявок через Iterator.remove() (Закриті міста: "
                + dispatcher.getClosedCitiesCopy() + ") ---");
        dispatcher.runFilteringAndReport();
    }
}
