package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

public class Task4OrderAnalyticsOptimizer {

    private static final int ORDER_COUNT = 10_000;

    // Незмінні моделі даних
    static final class Order {
        private final String orderId;
        private final String category;
        private final double amount;

        Order(String orderId, String category, double amount) {
            this.orderId = orderId;
            this.category = category;
            this.amount = amount;
        }

        String orderId() { return orderId; }
        String category() { return category; }
        double amount() { return amount; }
    }

    static final class Payment {
        private final String orderId;
        private final double paidAmount;

        Payment(String orderId, double paidAmount) {
            this.orderId = orderId;
            this.paidAmount = paidAmount;
        }

        String orderId() { return orderId; }
        double paidAmount() { return paidAmount; }
    }

    static final class ReconciliationResult {
        private final int matchedCount;
        private final int unpaidCount;
        private final int mismatchCount;
        private final long operationsCount;
        private final double elapsedMs;
        private final Map<String, Double> revenueByCategory;
        private final Map<String, Integer> ordersByCategory;

        ReconciliationResult(int matchedCount, int unpaidCount, int mismatchCount,
                             long operationsCount, double elapsedMs,
                             Map<String, Double> revenueByCategory,
                             Map<String, Integer> ordersByCategory) {
            this.matchedCount = matchedCount;
            this.unpaidCount = unpaidCount;
            this.mismatchCount = mismatchCount;
            this.operationsCount = operationsCount;
            this.elapsedMs = elapsedMs;
            this.revenueByCategory = new HashMap<>(revenueByCategory);
            this.ordersByCategory = new HashMap<>(ordersByCategory);
        }

        int matchedCount() { return matchedCount; }
        int unpaidCount() { return unpaidCount; }
        int mismatchCount() { return mismatchCount; }
        long operationsCount() { return operationsCount; }
        double elapsedMs() { return elapsedMs; }
        Map<String, Double> revenueByCategory() {
            return new HashMap<>(revenueByCategory);
        }
        Map<String, Integer> ordersByCategory() {
            return new HashMap<>(ordersByCategory);
        }
    }

    private static String categoryFor(int i) {
        switch (i % 4) {
            case 0: return "Books";
            case 1: return "Electronics";
            case 2: return "Gaming";
            default: return "Home";
        }
    }

    private static double amountFor(String category) {
        switch (category) {
            case "Books": return 100.0;
            case "Electronics": return 150.0;
            case "Gaming": return 200.0;
            case "Home": return 250.0;
            default: throw new IllegalArgumentException("Невідома категорія: " + category);
        }
    }

    private static List<Order> generateOrders() {
        List<Order> orders = new ArrayList<>(ORDER_COUNT);
        for (int i = 1; i <= ORDER_COUNT; i++) {
            String category = categoryFor(i);
            orders.add(new Order(
                    String.format(Locale.ROOT, "ORD-%05d", i),
                    category,
                    amountFor(category)
            ));
        }
        return orders;
    }

    private static List<Payment> generatePayments(List<Order> orders) {
        List<Payment> payments = new ArrayList<>(9_900);
        for (int i = 1; i <= ORDER_COUNT; i++) {
            if (i % 100 == 0) {
                continue; // 100 замовлень без оплати
            }

            Order order = orders.get(i - 1);
            double paidAmount = order.amount();

            if (i % 200 == 55) {
                paidAmount -= 10.0; // 50 оплат із розбіжністю
            }

            payments.add(new Payment(order.orderId(), paidAmount));
        }

        Collections.reverse(payments);
        return payments;
    }

    public static ReconciliationResult reconcileNaiveO2(
            List<Order> orders, List<Payment> payments) {

        long start = System.nanoTime();
        long operationsCount = 0;
        int matched = 0;
        int unpaid = 0;
        int mismatch = 0;
        Map<String, Double> revenueByCategory = new HashMap<>();
        Map<String, Integer> ordersByCategory = new HashMap<>();

        for (Order order : orders) {
            Payment foundPayment = null;

            for (Payment payment : payments) {
                operationsCount++;
                if (payment.orderId().equals(order.orderId())) {
                    foundPayment = payment;
                    break;
                }
            }

            if (foundPayment == null) {
                unpaid++;
            } else if (Double.compare(foundPayment.paidAmount(), order.amount()) == 0) {
                matched++;
                revenueByCategory.merge(order.category(), order.amount(), Double::sum);
                ordersByCategory.merge(order.category(), 1, Integer::sum);
            } else {
                mismatch++;
            }
        }

        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        return new ReconciliationResult(matched, unpaid, mismatch, operationsCount,
                elapsedMs, revenueByCategory, ordersByCategory);
    }

    public static ReconciliationResult reconcileFastON(
            List<Order> orders, List<Payment> payments) {

        long start = System.nanoTime();
        long operationsCount = 0;
        Map<String, Payment> paymentIndex = new HashMap<>(payments.size() * 2);

        for (Payment payment : payments) {
            paymentIndex.put(payment.orderId(), payment);
            operationsCount++;
        }

        int matched = 0;
        int unpaid = 0;
        int mismatch = 0;
        Map<String, Double> revenueByCategory = new HashMap<>();
        Map<String, Integer> ordersByCategory = new HashMap<>();

        for (Order order : orders) {
            Payment payment = paymentIndex.get(order.orderId());
            operationsCount++;

            if (payment == null) {
                unpaid++;
            } else if (Double.compare(payment.paidAmount(), order.amount()) == 0) {
                matched++;
                revenueByCategory.merge(order.category(), order.amount(), Double::sum);
                ordersByCategory.merge(order.category(), 1, Integer::sum);
            } else {
                mismatch++;
            }
        }

        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        return new ReconciliationResult(matched, unpaid, mismatch, operationsCount,
                elapsedMs, revenueByCategory, ordersByCategory);
    }

    private static boolean resultsAreEqual(ReconciliationResult a, ReconciliationResult b) {
        return a.matchedCount() == b.matchedCount()
                && a.unpaidCount() == b.unpaidCount()
                && a.mismatchCount() == b.mismatchCount()
                && a.revenueByCategory().equals(b.revenueByCategory())
                && a.ordersByCategory().equals(b.ordersByCategory());
    }

    private static void printResult(String title, ReconciliationResult result) {
        System.out.println(title);
        System.out.printf("  Підтверджено (matched): %,d | Неоплачено (unpaid): %,d | Розбіжність суми (mismatch): %,d%n",
                result.matchedCount(), result.unpaidCount(), result.mismatchCount());
        System.out.printf("  Кількість операцій/порівнянь: %,d%n", result.operationsCount());
        System.out.printf(Locale.US, "  Час виконання: %.3f мс%n", result.elapsedMs());
    }

    public static void main(String[] args) {
        List<Order> orders = generateOrders();
        List<Payment> payments = generatePayments(orders);

        System.out.println("================ ОПТИМІЗАТОР ЗВІРКИ ЗАМОВЛЕНЬ І ОПЛАТ (O(n^2) vs O(n)) ================");
        System.out.printf("Згенеровано набір даних: %,d замовлень | %,d банківських оплат (у зворотному порядку)%n",
                orders.size(), payments.size());

        ReconciliationResult naive = reconcileNaiveO2(orders, payments);
        ReconciliationResult fast = reconcileFastON(orders, payments);

        System.out.println();
        printResult("[1. СПОСІБ 1 — НАЇВНИЙ ПІДХІД (LIST + ВКЛАДЕНІ ЦИКЛИ, O(n^2))]:", naive);
        System.out.println();
        printResult("[2. СПОСІБ 2 — ОПТИМІЗОВАНИЙ ПІДХІД (ІНДЕКС HASHMAP, O(n))]:", fast);

        double operationsReduction = (double) naive.operationsCount() / fast.operationsCount();
        double timeSpeedup = fast.elapsedMs() > 0
                ? naive.elapsedMs() / fast.elapsedMs() : 0.0;

        System.out.println();
        System.out.println("[3. ПОРІВНЯЛЬНА ТАБЛИЦЯ ПРОДУКТИВНОСТІ ТА ВЕРИФІКАЦІЯ]:");
        System.out.println("+--------------------------+-----------+----------------+---------------+");
        System.out.println("| Підхід                   | Складність| Операції       | Час (мс)      |");
        System.out.println("+--------------------------+-----------+----------------+---------------+");
        System.out.printf(Locale.US, "| %-24s | %-9s | %,14d | %13.3f |%n",
                "Наївний (List, 2 цикли)", "O(n^2)", naive.operationsCount(), naive.elapsedMs());
        System.out.printf(Locale.US, "| %-24s | %-9s | %,14d | %13.3f |%n",
                "Оптимізований (HashMap)", "O(n)", fast.operationsCount(), fast.elapsedMs());
        System.out.println("+--------------------------+-----------+----------------+---------------+");
        System.out.printf("Ідентичність результатів обох алгоритмів: %s (%d / %d / %d)%n",
                resultsAreEqual(naive, fast) ? "TRUE" : "FALSE",
                fast.matchedCount(), fast.unpaidCount(), fast.mismatchCount());
        System.out.printf(Locale.US,
                "Скорочення кількості операцій: у %.2f раза | Прискорення часу: у %.2f раза%n",
                operationsReduction, timeSpeedup);

        System.out.println();
        System.out.println("[4. ФІНАЛЬНА СУМА ПІДТВЕРДЖЕНИХ ОПЛАТ ЗА КАТЕГОРІЯМИ (HASHMAP<STRING, DOUBLE>, O(n))]:");
        Map<String, Double> revenue = fast.revenueByCategory();
        Map<String, Integer> counts = fast.ordersByCategory();
        String[] displayOrder = {"Electronics", "Books", "Home", "Gaming"};
        double totalRevenue = 0.0;
        for (String category : displayOrder) {
            double categoryRevenue = revenue.getOrDefault(category, 0.0);
            totalRevenue += categoryRevenue;
            System.out.printf(Locale.US, "  - %-11s : %,12.2f грн (%,d оплачених замовлень)%n",
                    category, categoryRevenue, counts.getOrDefault(category, 0));
        }
        System.out.println("  ------------------------------------------------------------------");
        System.out.printf(Locale.US, "  РАЗОМ підтверджена виручка: %,12.2f грн (%,d замовлень)%n",
                totalRevenue, fast.matchedCount());
        System.out.println("========================================================================================");
    }
}
