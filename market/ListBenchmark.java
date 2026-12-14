package shop;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

public final class ListBenchmark {
    private ListBenchmark() {
    }

    public static List<ListBenchResult> run(int size) {
        int operations = Math.max(1, size / 10);
        warmUp();
        List<ListBenchResult> results = new ArrayList<>();
        results.add(insertMiddle("ArrayList", filled(new ArrayList<>(), size), operations));
        results.add(insertMiddle("LinkedList", filled(new LinkedList<>(), size), operations));
        results.add(insertWithIterator(filled(new LinkedList<>(), size), operations));
        results.add(removeMiddle("ArrayList", filled(new ArrayList<>(), size), operations));
        results.add(removeMiddle("LinkedList", filled(new LinkedList<>(), size), operations));
        return results;
    }

    private static void warmUp() {
        insertMiddle("ArrayList", filled(new ArrayList<>(), 5000), 500);
        insertMiddle("LinkedList", filled(new LinkedList<>(), 5000), 500);
        removeMiddle("ArrayList", filled(new ArrayList<>(), 5000), 500);
        removeMiddle("LinkedList", filled(new LinkedList<>(), 5000), 500);
        insertWithIterator(filled(new LinkedList<>(), 5000), 500);
    }

    private static List<Integer> filled(List<Integer> list, int size) {
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }

    private static ListBenchResult insertMiddle(String name, List<Integer> list, int operations) {
        long start = System.nanoTime();
        for (int i = 0; i < operations; i++) {
            list.add(list.size() / 2, i);
        }
        return new ListBenchResult(name, "вставка в середину: add(index)", operations, elapsed(start));
    }

    private static ListBenchResult insertWithIterator(List<Integer> list, int operations) {
        long start = System.nanoTime();
        ListIterator<Integer> iterator = list.listIterator(list.size() / 2);
        for (int i = 0; i < operations; i++) {
            iterator.add(i);
        }
        return new ListBenchResult("LinkedList", "вставка в середину: ListIterator.add", operations, elapsed(start));
    }

    private static ListBenchResult removeMiddle(String name, List<Integer> list, int operations) {
        long start = System.nanoTime();
        for (int i = 0; i < operations; i++) {
            list.remove(list.size() / 2);
        }
        return new ListBenchResult(name, "видалення з середини: remove(index)", operations, elapsed(start));
    }

    private static double elapsed(long start) {
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    public static String conclusion(List<ListBenchResult> results) {
        ListBenchResult arrayInsert = results.get(0);
        ListBenchResult linkedInsert = results.get(1);
        ListBenchResult iteratorInsert = results.get(2);
        ListBenchResult arrayRemove = results.get(3);
        ListBenchResult linkedRemove = results.get(4);
        StringBuilder sb = new StringBuilder();
        sb.append(compare("Вставка в середину через add(index)", arrayInsert, linkedInsert)).append('\n');
        sb.append(compare("Видалення з середини через remove(index)", arrayRemove, linkedRemove)).append('\n');
        sb.append(String.format("LinkedList через ListIterator.add: %.2f мс проти %.2f мс для add(index) (у %.0f разів швидше).%n",
                iteratorInsert.millis(), linkedInsert.millis(),
                linkedInsert.millis() / Math.max(iteratorInsert.millis(), 0.001)));
        sb.append("Пояснення: ArrayList зсуває частину масиву одним викликом System.arraycopy, а LinkedList для add(index) ");
        sb.append("і remove(index) спочатку проходить по посиланнях до середини (лінійний час). Сама вставка вузла коштує O(1), ");
        sb.append("тому LinkedList виграє лише тоді, коли позиція вже відома (ListIterator).");
        return sb.toString();
    }

    private static String compare(String title, ListBenchResult array, ListBenchResult linked) {
        boolean arrayFaster = array.millis() <= linked.millis();
        double ratio = arrayFaster
                ? linked.millis() / Math.max(array.millis(), 0.001)
                : array.millis() / Math.max(linked.millis(), 0.001);
        return String.format("%s: %s швидший у %.1f разів (ArrayList %.2f мс, LinkedList %.2f мс).",
                title, arrayFaster ? "ArrayList" : "LinkedList", ratio, array.millis(), linked.millis());
    }
}
