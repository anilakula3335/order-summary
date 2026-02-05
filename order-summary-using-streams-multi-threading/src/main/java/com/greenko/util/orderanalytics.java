package com.greenko.util;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

import java.util.*;
import java.util.stream.Collectors;

public class orderanalytics {

    public double getTotalRevenueForDeliveredOrders(List<Order> orders) {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.reducing(
                        0.0,
                        Order::getAmount,
                        Double::sum
                ));
    }

    public Map<String, Double> getRevenuePerCity(List<Order> orders) {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.groupingBy(
                        Order::getCity,
                        Collectors.reducing(0.0, Order::getAmount, Double::sum)
                ));
    }

    public Map<String, Double> getTopCategoriesByRevenue(List<Order> orders) {
        Map<String, Double> categoryRevenue =
                orders.stream()
                        .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                        .collect(Collectors.groupingBy(
                                Order::getCategory,
                                Collectors.reducing(0.0, Order::getAmount, Double::sum)
                        ));

        return categoryRevenue.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
