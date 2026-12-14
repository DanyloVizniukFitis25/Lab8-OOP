package shop;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ConcurrentModificationException;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Predicate;

public class Catalog implements Serializable, Iterable<Product> {
    private static final long serialVersionUID = 6L;

    private final Repository<Product, Integer> products = new Repository<>("Товар");
    private int nextId = 1;
    private transient int modCount;

    public int nextId() {
        return nextId++;
    }

    public int peekNextId() {
        return nextId;
    }

    public void setNextId(int value) {
        nextId = Math.max(nextId, value);
    }

    public void register(Product product) {
        products.save(product);
        modCount++;
        nextId = Math.max(nextId, product.getId() + 1);
    }

    public Optional<Product> findBySku(String sku) {
        return products.findFirst(p -> p.getSku().equals(sku));
    }

    public Repository<Product, Integer> getRepository() {
        return products;
    }

    public void add(Product product) {
        products.save(product);
        modCount++;
    }

    public Optional<Product> find(int id) {
        return products.findById(id);
    }

    public Product get(int id) throws EntityNotFoundException {
        return products.getById(id);
    }

    public Optional<Product> findFirst(Predicate<? super Product> filter) {
        return products.findFirst(filter);
    }

    public Optional<Product> remove(int id) {
        Optional<Product> removed = products.deleteById(id);
        if (removed.isPresent()) {
            modCount++;
        }
        return removed;
    }

    public Catalog copy() {
        Catalog copy = new Catalog();
        for (Product product : this) {
            copy.register(product);
        }
        copy.setNextId(nextId);
        return copy;
    }

    @Override
    public Iterator<Product> iterator() {
        return new ProductIterator();
    }

    private final class ProductIterator implements Iterator<Product> {
        private final List<Product> snapshot = products.findAll();
        private int cursor = 0;
        private int lastReturned = -1;
        private int expectedModCount = modCount;

        @Override
        public boolean hasNext() {
            return cursor < snapshot.size();
        }

        @Override
        public Product next() {
            checkForComodification();
            if (!hasNext()) {
                throw new NoSuchElementException("Каталог більше не містить товарів");
            }
            lastReturned = cursor++;
            return snapshot.get(lastReturned);
        }

        @Override
        public void remove() {
            if (lastReturned < 0) {
                throw new IllegalStateException("Метод next() ще не викликався або товар уже видалено");
            }
            checkForComodification();
            products.deleteById(snapshot.get(lastReturned).getId());
            modCount++;
            expectedModCount = modCount;
            lastReturned = -1;
        }

        private void checkForComodification() {
            if (expectedModCount != modCount) {
                throw new ConcurrentModificationException("Каталог змінено під час обходу");
            }
        }
    }

    public int size() {
        return products.count();
    }

    public List<Product> getAll() {
        return products.findAll();
    }

    public int totalPages(int pageSize) {
        return pageCount(products.count(), pageSize);
    }

    public List<Product> getPage(int page, int pageSize) {
        return page(getAll(), page, pageSize);
    }

    public List<Product> search(SearchCriteria criteria) {
        return products.findAll(criteria::matches);
    }

    public static int pageCount(int total, int pageSize) {
        return Math.max(1, (int) Math.ceil(total / (double) pageSize));
    }

    public static List<Product> page(List<Product> list, int page, int pageSize) {
        int from = Math.max(0, (page - 1) * pageSize);
        if (from >= list.size()) {
            return new ArrayList<>();
        }
        int to = Math.min(list.size(), from + pageSize);
        return new ArrayList<>(list.subList(from, to));
    }
}
