package shop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

public class PriceIndex {
    private final NavigableMap<Double, List<Product>> index = new TreeMap<>();

    public PriceIndex(Collection<? extends Product> products) {
        for (Product p : products) {
            index.computeIfAbsent(p.getPrice(), key -> new ArrayList<>()).add(p);
        }
    }

    public boolean isEmpty() {
        return index.isEmpty();
    }

    public List<Product> range(double from, double to) {
        List<Product> result = new ArrayList<>();
        for (List<Product> bucket : index.subMap(from, true, to, true).values()) {
            result.addAll(bucket);
        }
        return result;
    }

    public int countBelow(double price) {
        int count = 0;
        for (List<Product> bucket : index.headMap(price, false).values()) {
            count += bucket.size();
        }
        return count;
    }

    public Optional<Product> cheapest() {
        return first(index.firstEntry());
    }

    public Optional<Product> mostExpensive() {
        return first(index.lastEntry());
    }

    public Optional<Product> cheapestAtLeast(double price) {
        return first(index.ceilingEntry(price));
    }

    public Optional<Product> mostExpensiveAtMost(double price) {
        return first(index.floorEntry(price));
    }

    public Optional<Product> closestTo(double price) {
        Map.Entry<Double, List<Product>> below = index.floorEntry(price);
        Map.Entry<Double, List<Product>> above = index.ceilingEntry(price);
        if (below == null) {
            return first(above);
        }
        if (above == null) {
            return first(below);
        }
        return price - below.getKey() <= above.getKey() - price ? first(below) : first(above);
    }

    private Optional<Product> first(Map.Entry<Double, List<Product>> entry) {
        return entry == null ? Optional.empty() : Optional.of(entry.getValue().get(0));
    }
}
