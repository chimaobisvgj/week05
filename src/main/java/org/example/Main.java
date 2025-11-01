import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

//Real Estate Example
public static void main(String[] args) {

    // Create sample data manually
    TreeSet<RealEstate> properties = new TreeSet<>();

    properties.add(new RealEstate("Budapest", 250000, 100, 4, Genre.CONDOMINIUM));
    properties.add(new RealEstate("Debrecen", 220000, 120, 5, Genre.FAMILYHOUSE));
    properties.add(new RealEstate("Nyíregyháza", 110000, 60, 2, Genre.FARM));
    properties.add(new Panel("Budapest", 180000, 70, 3, Genre.CONDOMINIUM, 4, false));
    properties.add(new Panel("Debrecen", 120000, 35, 2, Genre.CONDOMINIUM, 0, true));

    // === Display Results ===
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

    System.out.println("--- Real Estate Report ---");
    System.out.printf("Average sqm price: %.2f Ft%n", avgPricePerSqm);
    System.out.printf("Cheapest property: %d Ft%n", cheapest);
    System.out.printf("Avg sqm/room of most expensive Budapest apartment: %.2f%n", avgSqmPerRoomBp);
    System.out.printf("Total price of all properties: %d Ft%n", totalPrice);
    System.out.println("Condominiums cheaper than average:");
    cheapCondo.forEach(System.out::println);
}