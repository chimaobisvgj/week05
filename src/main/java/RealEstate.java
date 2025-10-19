import java.io.*;
import java.util.*;

// 1. ENUM
enum Genre {
    FAMILYHOUSE, CONDOMINIUM, FARM
}

// 2. INTERFACE for RealEstate
interface PropertyInterface {
    void makeDiscount(int percent);
    int getTotalPrice();
    double averageSqmPerRoom();
    String toString();
}

// 3. RealEstate CLASS
class RealEstate implements PropertyInterface, Comparable<RealEstate> {
    protected String city;
    protected double price;  // price per sqm
    protected int sqm;
    protected double numberOfRooms;
    protected Genre genre;

    public RealEstate(String city, double price, int sqm, double numberOfRooms, Genre genre) {
        this.city = city;
        this.price = price;
        this.sqm = sqm;
        this.numberOfRooms = numberOfRooms;
        this.genre = genre;
    }

    @Override
    public void makeDiscount(int percent) {
        price -= price * percent / 100.0;
    }

    @Override
    public int getTotalPrice() {
        double total = price * sqm;
        // Adjust by city
        switch (city) {
            case "Budapest": total *= 1.30; break;
            case "Debrecen": total *= 1.20; break;
            case "Nyíregyháza": total *= 1.15; break;
        }
        return (int) total;
    }

    @Override
    public double averageSqmPerRoom() {
        return sqm / numberOfRooms;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) %.0f Ft/sqm, %d sqm, %.0f rooms, genre=%s, TotalPrice=%d Ft, AvgSqm/Room=%.2f",
                getClass().getSimpleName(), city, price, sqm, numberOfRooms, genre, getTotalPrice(), averageSqmPerRoom());
    }

    @Override
    public int compareTo(RealEstate o) {
        return Integer.compare(this.getTotalPrice(), o.getTotalPrice());
    }
}

// 4. PANEL INTERFACE
interface PanelInterface {
    boolean hasSameAmount(RealEstate other);
    int roomprice();
}

// 5. PANEL CLASS
class Panel extends RealEstate implements PanelInterface {
    private int floor;
    private boolean isInsulated;

    public Panel(String city, double price, int sqm, double numberOfRooms, Genre genre, int floor, boolean isInsulated) {
        super(city, price, sqm, numberOfRooms, genre);
        this.floor = floor;
        this.isInsulated = isInsulated;
    }

    @Override
    public int getTotalPrice() {
        double total = super.getTotalPrice();

        // Adjust by floor
        if (floor >= 0 && floor <= 2) total *= 1.05;
        if (floor == 10) total *= 0.95;
        if (isInsulated) total *= 1.05;

        return (int) total;
    }

    @Override
    public boolean hasSameAmount(RealEstate other) {
        return this.getTotalPrice() == other.getTotalPrice();
    }

    @Override
    public int roomprice() {
        return (int) (price * sqm / numberOfRooms);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(", floor=%d, insulated=%b", floor, isInsulated);
    }
}

// 6. MAIN AGENT CLASS
class RealEstateAgent {
    static TreeSet<RealEstate> properties = new TreeSet<>();

    public static void main(String[] args) {
        loadProperties();
        displayAndSaveResults();
    }

    // Load from file or manually if file not found
    static void loadProperties() {
        try (BufferedReader br = new BufferedReader(new FileReader("realestates.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("#");
                if (p[0].equalsIgnoreCase("REALESTATE")) {
                    properties.add(new RealEstate(
                            p[1], Double.parseDouble(p[2]), Integer.parseInt(p[3]),
                            Double.parseDouble(p[4]), Genre.valueOf(p[5])
                    ));
                } else if (p[0].equalsIgnoreCase("PANEL")) {
                    boolean insulated = p[7].equalsIgnoreCase("yes");
                    properties.add(new Panel(
                            p[1], Double.parseDouble(p[2]), Integer.parseInt(p[3]),
                            Double.parseDouble(p[4]), Genre.valueOf(p[5]),
                            Integer.parseInt(p[6]), insulated
                    ));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read file, loading sample data...");
            properties.add(new RealEstate("Budapest", 250000, 100, 4, Genre.CONDOMINIUM));
            properties.add(new RealEstate("Debrecen", 220000, 120, 5, Genre.FAMILYHOUSE));
            properties.add(new Panel("Budapest", 180000, 70, 3, Genre.CONDOMINIUM, 4, false));
        }
    }

    static void displayAndSaveResults() {
        try (PrintWriter pw = new PrintWriter("outputRealEstate.txt")) {
            double avgPricePerSqm = properties.stream().mapToDouble(p -> p.price).average().orElse(0);
            int cheapest = properties.first().getTotalPrice();
            Optional<RealEstate> mostExpensiveBp = properties.stream()
                    .filter(p -> p.city.equals("Budapest"))
                    .max(Comparator.comparingInt(RealEstate::getTotalPrice));
            double avgSqmPerRoomBp = mostExpensiveBp.map(RealEstate::averageSqmPerRoom).orElse(0.0);
            int totalPrice = properties.stream().mapToInt(RealEstate::getTotalPrice).sum();
            double avgTotalPrice = properties.stream().mapToInt(RealEstate::getTotalPrice).average().orElse(0);

            List<RealEstate> cheapCondo = properties.stream()
                    .filter(p -> p.genre == Genre.CONDOMINIUM && p.getTotalPrice() <= avgTotalPrice)
                    .toList();

            String output = """
                    --- Real Estate Report ---
                    Average sqm price: %.2f Ft
                    Cheapest property: %d Ft
                    Avg sqm/room of most expensive Budapest apartment: %.2f
                    Total price of all properties: %d Ft
                    Condominiums cheaper than average:
                    %s
                    """.formatted(
                    avgPricePerSqm,
                    cheapest,
                    avgSqmPerRoomBp,
                    totalPrice,
                    cheapCondo
            );

            System.out.println(output);
            pw.println(output);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}