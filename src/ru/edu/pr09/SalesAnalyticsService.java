package ru.edu.pr09;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SalesAnalyticsService {

    // TODO 1: Топ-N продаж выше порога
    public List<Sale> topSales(List<Sale> sales, double minAmount, int limit) {
        return sales.stream()
                .filter(s -> s.amount() >= minAmount)
                .sorted(Comparator.comparingDouble(Sale::amount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // TODO 2: Максимальная продажа
    public Optional<Sale> maxSale(List<Sale> sales) {
        return sales.stream()
                .max(Comparator.comparingDouble(Sale::amount));
    }

    // TODO 3: Сумма по менеджерам
    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)
                ));
    }

    // TODO 4: Средняя сумма по региону
    public double averageByRegion(List<Sale> sales, String region) {
        return sales.stream()
                .filter(s -> s.region().equals(region))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    // --- ЧАСТЬ Б (Вариант 3): новый метод анализа ---
    // Например, получить список продаж, превышающих среднюю по всем
    public List<Sale> salesAboveAverage(List<Sale> sales) {
        double avg = sales.stream()
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
        return sales.stream()
                .filter(s -> s.amount() > avg)
                .collect(Collectors.toList());
    }
}