package shop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

public class OrderQueue {
    private final Queue<Invoice> queue = new ArrayDeque<>();

    public OrderQueue(Collection<Invoice> invoices) {
        List<Invoice> waiting = new ArrayList<>();
        for (Invoice invoice : invoices) {
            if (invoice.getStatus() == OrderStatus.NEW) {
                waiting.add(invoice);
            }
        }
        waiting.sort(Comparator.comparing(Invoice::getCreatedAt));
        queue.addAll(waiting);
    }

    public Optional<Invoice> peek() {
        return Optional.ofNullable(queue.peek());
    }

    public Optional<Invoice> poll() {
        return Optional.ofNullable(queue.poll());
    }

    public int size() {
        return queue.size();
    }

    public List<Invoice> asList() {
        return new ArrayList<>(queue);
    }
}
