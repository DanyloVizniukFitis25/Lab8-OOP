package shop;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public final class ProductComparators {
    private static final Collator COLLATOR = Collator.getInstance(Locale.forLanguageTag("uk-UA"));

    public static final Comparator<Product> BY_NAME =
            ((Comparator<Product>) (a, b) -> COLLATOR.compare(a.getName(), b.getName()))
                    .thenComparing(Comparator.<Product>naturalOrder());

    public static final Comparator<Product> BY_PRICE =
            Comparator.comparingDouble(Product::getPrice).thenComparing(Comparator.<Product>naturalOrder());

    public static final Comparator<Product> BY_STOCK_DESC =
            Comparator.comparingInt(Product::getStock).reversed().thenComparing(Comparator.<Product>naturalOrder());

    public static final Comparator<Product> BY_CATEGORY_THEN_PRICE_DESC =
            Comparator.comparing(Product::getCategory, COLLATOR)
                    .thenComparing(Comparator.comparingDouble(Product::getPrice).reversed())
                    .thenComparing(Comparator.<Product>naturalOrder());

    private ProductComparators() {
    }
}
