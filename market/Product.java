package shop;

import java.io.Serializable;
import java.util.Objects;

public abstract class Product implements Serializable, Identifiable<Integer>, Comparable<Product> {
    private static final long serialVersionUID = 6L;

    private final int id;
    private String name;
    private double price;
    private int stock;

    protected Product(int id, String name, double price, int stock) {
        this.id = id;
        setName(name);
        setPrice(price);
        setStock(stock);
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("назва", name, "Назва не може бути порожньою");
        }
        this.name = name.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new InvalidInputException("ціна", price, "Ціна не може бути від'ємною");
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new InvalidInputException("кількість", stock, "Кількість не може бути від'ємною");
        }
        this.stock = stock;
    }

    public void reduceStock(int amount) throws InsufficientStockException {
        if (amount <= 0) {
            throw new InvalidInputException("кількість", amount, "Кількість має бути більшою за нуль");
        }
        if (amount > stock) {
            throw new InsufficientStockException(id, name, amount, stock);
        }
        stock -= amount;
    }

    public ProductStatus getStatus() {
        return ProductStatus.of(stock);
    }

    public double getFinalPrice() {
        return price * (1 - getDiscountRate());
    }

    public abstract String getCategory();

    public abstract String getSpecificLabel();

    public abstract String getSpecificValue();

    public abstract void setSpecificValue(String value);

    public abstract double getDiscountRate();

    public abstract double getShippingFee(int quantity);

    public abstract String getSkuPrefix();

    public String getSku() {
        return String.format("%s-%04d", getSkuPrefix(), id);
    }

    @Override
    public int compareTo(Product other) {
        return getSku().compareTo(other.getSku());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Product) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCategory(), id);
    }

    @Override
    public String toString() {
        return String.format("%-4d %-8s %-12s %-24s %10.2f %6d %-12s %s: %s",
                id, getSku(), getCategory(), name, price, stock, getStatus().getLabel(), getSpecificLabel(), getSpecificValue());
    }
}
