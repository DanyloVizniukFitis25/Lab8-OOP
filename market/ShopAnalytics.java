package shop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;

public final class ShopAnalytics {
    private ShopAnalytics() {
    }

    public static Map<String, List<Product>> groupByCategory(Collection<? extends Product> products) {
        Map<String, List<Product>> groups = new TreeMap<>();
        for (Product p : products) {
            groups.computeIfAbsent(p.getCategory(), key -> new ArrayList<>()).add(p);
        }
        return groups;
    }

    public static NavigableSet<String> uniqueCustomers(Collection<Invoice> invoices) {
        NavigableSet<String> customers = new TreeSet<>();
        for (Invoice invoice : invoices) {
            customers.add(invoice.getCustomerName());
        }
        return customers;
    }

    public static Map<String, Double> totalsByCustomer(Collection<Invoice> invoices) {
        Map<String, Double> totals = new TreeMap<>();
        for (Invoice invoice : invoices) {
            if (invoice.getStatus() != OrderStatus.CANCELLED) {
                totals.merge(invoice.getCustomerName(), invoice.getTotal(), Double::sum);
            }
        }
        return totals;
    }

    public static Map<OrderStatus, Integer> countByStatus(Collection<Invoice> invoices) {
        Map<OrderStatus, Integer> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            counts.put(status, 0);
        }
        for (Invoice invoice : invoices) {
            counts.merge(invoice.getStatus(), 1, Integer::sum);
        }
        return counts;
    }
}
