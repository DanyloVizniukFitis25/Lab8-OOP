package shop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

public class RecentlyViewed {
    private final Deque<Product> items = new ArrayDeque<>();
    private final int capacity;

    public RecentlyViewed(int capacity) {
        this.capacity = capacity;
    }

    public void view(Product product) {
        items.remove(product);
        items.addFirst(product);
        while (items.size() > capacity) {
            items.pollLast();
        }
    }

    public void forget(Product product) {
        items.remove(product);
    }

    public Optional<Product> latest() {
        return Optional.ofNullable(items.peekFirst());
    }

    public List<Product> asList() {
        return new ArrayList<>(items);
    }

    public int size() {
        return items.size();
    }
}
