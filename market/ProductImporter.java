package shop;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ProductImporter {
    public static final String SAMPLE = """
            # категорія;назва;ціна;кількість;деталь
            electronics;  планшет Galaxy   Tab ;8999,50;12;24
            Одяг;"Светр вовняний";1250;20;m
            books;Лісова пісня;185,00;40;Леся Українка
            electronics;Кабель USB-C;120;-3;6
            clothing;Футболка;abc;10;L
            toys;Конструктор;500;5;3+
            books;Без автора;150;5
            """;

    private ProductImporter() {
    }

    public static ImportResult parse(String text, Catalog catalog) {
        List<Product> imported = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        String[] lines = text.split("\\R");
        int processed = 0;
        Set<String> knownNames = new HashSet<>();
        for (Product existing : catalog) {
            knownNames.add(existing.getName().toLowerCase());
        }
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            processed++;
            try {
                Product product = parseLine(line, catalog.peekNextId());
                if (!knownNames.add(product.getName().toLowerCase())) {
                    throw new InvalidInputException("назва", product.getName(), "Товар з такою назвою вже існує");
                }
                catalog.register(product);
                imported.add(product);
            } catch (InvalidInputException e) {
                errors.add("Рядок " + (i + 1) + ": " + e.getMessage() + " [" + preview(line) + "]");
            }
        }
        return new ImportResult(processed, imported, errors);
    }

    static Product parseLine(String line, int id) {
        int firstSeparator = line.indexOf(';');
        if (firstSeparator < 0) {
            throw new InvalidInputException("рядок", line, "Відсутній роздільник \";\"");
        }
        String categoryText = line.substring(0, firstSeparator).trim().toLowerCase();
        String[] fields = line.substring(firstSeparator + 1).split(";", -1);
        if (fields.length != 4) {
            throw new InvalidInputException("рядок", line,
                    "Очікується 5 полів (категорія;назва;ціна;кількість;деталь), знайдено " + (fields.length + 1));
        }
        int type = categoryType(categoryText);
        String name = normalizeName(fields[0]);
        double price = Parsers.parseDouble("ціна", Validator.PRICE.require(fields[1]));
        int stock = Parsers.parseInt("кількість", fields[2]);
        String specific = fields[3].trim();
        return ProductFactory.create(type, id, name, price, stock, specific);
    }

    private static int categoryType(String category) {
        return switch (category) {
            case "electronics", "електроніка" -> 1;
            case "clothing", "одяг" -> 2;
            case "books", "книги" -> 3;
            default -> throw new InvalidInputException("категорія", category, "Невідома категорія: " + category);
        };
    }

    private static String normalizeName(String raw) {
        String cleaned = raw.replace("\"", "").replaceAll("\\s+", " ").trim();
        if (cleaned.isEmpty()) {
            throw new InvalidInputException("назва", raw, "Назва не може бути порожньою");
        }
        return cleaned.substring(0, 1).toUpperCase() + cleaned.substring(1);
    }

    private static String preview(String line) {
        return line.length() > 40 ? line.substring(0, 37) + "..." : line;
    }
}
