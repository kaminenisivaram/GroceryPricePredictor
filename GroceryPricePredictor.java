import java.io.*;
import java.util.*;

class Product {
    String name;
    String category;
    double price;

    Product(String name, String category, double price) {
        this.name = name.toLowerCase();
        this.category = category.toLowerCase();
        this.price = price;
    }
}

public class GroceryPricePredictor {
    private static final String FILE_NAME = "products.txt";
    private static Map<String, Product> productMap = new HashMap<>();
    private static Map<String, List<Double>> categoryPrices = new HashMap<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadProducts();

        System.out.println("--- Available Products ---");
        for (Product p : productMap.values()) {
            System.out.println(p.name + " (" + p.category + ") - $" + p.price);
        }

        System.out.print("\nEnter your budget (or 0 if none): ");
        double budget = sc.nextDouble();
        sc.nextLine();

        Map<String, Integer> shoppingList = new HashMap<>();
        while (true) {
            System.out.print("Enter product name from above list (or 'done' to finish): ");
            String name = sc.nextLine().trim().toLowerCase();
            if (name.equals("done")) break;

            if (!productMap.containsKey(name)) {
                System.out.println("Product not in list! Try again.");
                continue;
            }

            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();
            sc.nextLine();
            shoppingList.put(name, shoppingList.getOrDefault(name, 0) + qty);
        }

        double total = 0;
        System.out.println("\n--- Shopping List ---");
        for (Map.Entry<String, Integer> entry : shoppingList.entrySet()) {
            String name = entry.getKey();
            int qty = entry.getValue();
            double price = getPrice(name);
            System.out.println(name + " x" + qty + " = $" + (price * qty));
            total += price * qty;
        }

        System.out.println("\nPredicted total: $" + total);
        if (budget > 0 && total > budget) {
            System.out.println("Warning: You are over your budget!");
        }
    }

    private static double getPrice(String name) {
        if (productMap.containsKey(name)) {
            return productMap.get(name).price;
        } else {
            return productMap.values().stream().mapToDouble(p -> p.price).average().orElse(5.0);
        }
    }

    private static void loadProducts() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            productMap.put("apple", new Product("apple", "fruit", 10));
            productMap.put("banana", new Product("banana", "fruit", 5));
            productMap.put("milk", new Product("milk", "dairy", 20));
            productMap.put("bread", new Product("bread", "bakery", 15));
            productMap.put("eggs", new Product("eggs", "dairy", 12));
            productMap.put("cheese", new Product("cheese", "dairy", 25));
            productMap.put("rice", new Product("rice", "grain", 40));
            productMap.put("chicken", new Product("chicken", "meat", 50));
            productMap.put("orange", new Product("orange", "fruit", 8));
            productMap.put("tomato", new Product("tomato", "vegetable", 6));

            for (Product p : productMap.values()) {
                categoryPrices.computeIfAbsent(p.category, k -> new ArrayList<>()).add(p.price);
            }

            saveProducts();
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String name = parts[0].toLowerCase();
                    String category = parts[1].toLowerCase();
                    double price = Double.parseDouble(parts[2]);
                    Product p = new Product(name, category, price);
                    productMap.put(name, p);
                    categoryPrices.computeIfAbsent(category, k -> new ArrayList<>()).add(price);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
    }

    private static void saveProducts() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Product p : productMap.values()) {
                bw.write(p.name + "," + p.category + "," + p.price);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }
}