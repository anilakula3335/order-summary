
package com.greenko.util;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;
 
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
 
public class ParallelOrderAnalytics {
 
    private static final ExecutorService executorService = Executors.newFixedThreadPool(3);
 
    
    public Future<Double> getTotalRevenueForDeliveredOrders(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .mapToDouble(Order::getAmount)
                  .sum()
        );
    }
 
    
    public Future<Map<String, Double>> getRevenuePerCity(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .collect(Collectors.groupingBy(Order::getCity, Collectors.summingDouble(Order::getAmount)))
        );
    }
 
    // Method 3: Top 3 categories by revenue (parallelized)
    public Future<Map<String, Double>> getTopCategoriesByRevenue(List<Order> orders) {
        return executorService.submit(() -> 
            orders.stream()
                  .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                  .collect(Collectors.groupingBy(Order::getCategory, Collectors.summingDouble(Order::getAmount)))
                  .entrySet()
                  .stream()
                  .sorted((entry1, entry2) -> Double.compare(entry2.getValue(), entry1.getValue()))
                  .limit(3)
                  .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new))
        );
    }
 
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // Sample data (replace with real data)
        List<Order> orders = Arrays.asList(
            new Order("O1", "C1", "ELECTRONICS", 200, "Hyderabad", OrderStatus.DELIVERED),
            new Order("O2", "C2", "BOOKS", 100, "Bangalore", OrderStatus.CANCELLED),
            new Order("O3", "C3", "ELECTRONICS", 300, "Banglore", OrderStatus.DELIVERED),
            new Order("O4", "C4", "PENS", 400, "Vijayawada", OrderStatus.DELIVERED)
        );
 
        ParallelOrderAnalytics analytics = new ParallelOrderAnalytics();
 
        // Get results in parallel
        Future<Double> totalRevenueFuture = analytics.getTotalRevenueForDeliveredOrders(orders);
        Future<Map<String, Double>> revenuePerCityFuture = analytics.getRevenuePerCity(orders);
        Future<Map<String, Double>> topCategoriesFuture = analytics.getTopCategoriesByRevenue(orders);
 
        // Wait for results
        double totalRevenue = totalRevenueFuture.get();
        Map<String, Double> revenuePerCity = revenuePerCityFuture.get();
        Map<String, Double> topCategories = topCategoriesFuture.get();
 
        // Print results
        System.out.println("Total Revenue for Delivered Orders: " + totalRevenue);
        System.out.println("Revenue Per City: " + revenuePerCity);
        System.out.println("Top Categories by Revenue: " + topCategories);
        // Shutdown the executor service
        executorService.shutdown();
    }
}
