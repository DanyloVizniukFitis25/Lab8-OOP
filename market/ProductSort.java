package shop;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public enum ProductSort {
    NATURAL("Природний порядок: за артикулом (Comparable)", Comparator.naturalOrder()),
    NAME("За назвою, А-Я (Comparator)", ProductComparators.BY_NAME),
    PRICE_ASC("За ціною, від дешевих (Comparator)", ProductComparators.BY_PRICE),
    PRICE_DESC("За ціною, від дорогих (Comparator.reversed)", ProductComparators.BY_PRICE.reversed()),
    STOCK_DESC("За залишком, від більшого (Comparator)", ProductComparators.BY_STOCK_DESC),
    CATEGORY_PRICE("За категорією, потім за ціною спадно (thenComparing)", ProductComparators.BY_CATEGORY_THEN_PRICE_DESC);

    private final String label;
    private final Comparator<Product> comparator;

    ProductSort(String label, Comparator<Product> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String getLabel() {
        return label;
    }

    public Comparator<Product> getComparator() {
        return comparator;
    }

    public List<Product> sorted(List<Product> products) {
        List<Product> copy = new ArrayList<>(products);
        copy.sort(comparator);
        return copy;
    }
}
