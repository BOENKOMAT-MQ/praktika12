package ru.edu.pr09;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean cond) {
        if (cond) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Unit-проверки ПР №12 ===");
        
        SalesAnalyticsService service = new SalesAnalyticsService();
        List<Sale> sales = new ArrayList<>();
        sales.add(new Sale("S1", "Ivanov", "Moscow", 150000));
        sales.add(new Sale("S2", "Petrova", "SPb", 92000));
        sales.add(new Sale("S3", "Ivanov", "Moscow", 240000));
        sales.add(new Sale("S4", "Lee", "Kazan", 45000));

        // --- Проверки topSales (3) ---
        List<Sale> top = service.topSales(sales, 100000, 2);
        check("topSales: размер 2", top.size() == 2);
        check("topSales: первая S3 (240000)", top.get(0).id().equals("S3"));
        check("topSales: вторая S1 (150000)", top.get(1).id().equals("S1"));

        // --- Проверки maxSale (2) ---
        Optional<Sale> max = service.maxSale(sales);
        check("maxSale: найден (isPresent)", max.isPresent());
        check("maxSale: это S3", max.get().id().equals("S3"));

        // --- Проверки totalsByManager (3) ---
        Map<String, Double> totals = service.totalsByManager(sales);
        check("totalsByManager: размер 3", totals.size() == 3);
        check("totalsByManager: Ivanov = 390000", totals.get("Ivanov") == 390000.0);
        check("totalsByManager: Petrova = 92000", totals.get("Petrova") == 92000.0);

        // --- Проверки averageByRegion (3) ---
        check("averageByRegion: Moscow = 195000", service.averageByRegion(sales, "Moscow") == 195000.0);
        check("averageByRegion: SPb = 92000", service.averageByRegion(sales, "SPb") == 92000.0);
        check("averageByRegion: нет региона -> 0.0", service.averageByRegion(sales, "Unknown") == 0.0);

        // --- Вариант 3 (Часть Б): salesAboveAverage (2) ---
        List<Sale> aboveAvg = service.salesAboveAverage(sales);
        // Средняя по всем = (150 + 92 + 240 + 45) / 4 = 131.75
        // Выше средней: S1 (150) и S3 (240) -> 2 штуки
        check("salesAboveAverage: размер 2", aboveAvg.size() == 2);
        check("salesAboveAverage: содержит S3", aboveAvg.stream().anyMatch(s -> s.id().equals("S3")));

        // --- Data-driven ---
        System.out.println("\n=== Data-driven (sample.csv) ===");
        List<String> lines = Files.readAllLines(Path.of("data/sample.csv"));
        List<Sale> csvSales = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split(";");
            csvSales.add(new Sale(parts[0], parts[1], parts[2], Double.parseDouble(parts[3])));
        }
        
        check("csv: загружено 5 строк", csvSales.size() == 5);
        check("csv: максимальная = 240000", service.maxSale(csvSales).get().amount() == 240000.0);
        check("csv: в топе от 100000 ровно 3", service.topSales(csvSales, 100000, 10).size() == 3);
        System.out.println("\nИТОГО: passed=" + passed + ", failed=" + failed);
        if (failed > 0) System.exit(1);
    }
}