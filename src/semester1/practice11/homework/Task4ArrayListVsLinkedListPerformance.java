package semester1.practice11.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class Task4ArrayListVsLinkedListPerformance {

    private static final int ELEMENT_COUNT = 20_000;

    public static void main(String[] args) {
        System.out.println("================ БЕНЧМАРК ТА РОБОТА ЗІ СПИСКАМИ ================");

        benchmarkInsertionAtBeginning();
        benchmarkInsertionInMiddle();
        demonstrateSorting();
        demonstrateSubList();

        System.out.println("===============================================================");
    }

    private static void benchmarkInsertionAtBeginning() {
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        long arrayStart = System.nanoTime();
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            arrayList.add(0, i);
        }
        long arrayTime = System.nanoTime() - arrayStart;

        long linkedStart = System.nanoTime();
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            linkedList.add(0, i);
        }
        long linkedTime = System.nanoTime() - linkedStart;

        System.out.println("\n1. БЕНЧМАРК ВСТАВКИ НА ПОЧАТОК (" + ELEMENT_COUNT + " елементів):");
        printTimes(arrayTime, linkedTime);
        System.out.println("   Очікувана перевага: LinkedList, оскільки вставка на початок не потребує зсуву масиву.");
    }

    private static void benchmarkInsertionInMiddle() {
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        long arrayStart = System.nanoTime();
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            arrayList.add(arrayList.size() / 2, i);
        }
        long arrayTime = System.nanoTime() - arrayStart;

        long linkedStart = System.nanoTime();
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            linkedList.add(linkedList.size() / 2, i);
        }
        long linkedTime = System.nanoTime() - linkedStart;

        System.out.println("\n2. БЕНЧМАРК ВСТАВКИ В СЕРЕДИНУ (" + ELEMENT_COUNT + " елементів):");
        printTimes(arrayTime, linkedTime);
        System.out.println("   Для LinkedList пошук вузла за індексом також потребує проходу списком.");
    }

    private static void printTimes(long arrayNanos, long linkedNanos) {
        System.out.printf("   - Час для ArrayList:  %.2f мс%n", arrayNanos / 1_000_000.0);
        System.out.printf("   - Час для LinkedList: %.2f мс%n", linkedNanos / 1_000_000.0);
        if (arrayNanos < linkedNanos) {
            System.out.println("   Висновок: у цьому запуску швидше спрацював ArrayList.");
        } else if (linkedNanos < arrayNanos) {
            System.out.println("   Висновок: у цьому запуску швидше спрацював LinkedList.");
        } else {
            System.out.println("   Висновок: час виконання практично однаковий.");
        }
    }

    private static void demonstrateSorting() {
        List<Integer> numbers = new ArrayList<>();
        Random random = new Random(42);

        for (int i = 0; i < 10; i++) {
            numbers.add(random.nextInt(100));
        }

        System.out.println("\n3. СОРТУВАННЯ СПИСКУ:");
        System.out.println("   До сортування:    " + numbers);
        Collections.sort(numbers);
        System.out.println("   Після сортування: " + numbers);
    }

    private static void demonstrateSubList() {
        List<Integer> numbers = new ArrayList<>(
                List.of(45, 12, 89, 3, 22, 67)
        );

        System.out.println("\n4. РОБОТА З subList():");
        System.out.println("   Оригінальний список: " + numbers);

        List<Integer> part = numbers.subList(1, 4);
        System.out.println("   Виділений subList(1, 4): " + part);

        System.out.println("   Змінюємо перший елемент підсписку на 999...");
        part.set(0, 999);

        System.out.println("   Оновлений subList:      " + part);
        System.out.println("   Оновлений оригінальний список: " + numbers);
        System.out.println("   Зміна відобразилася в оригіналі, бо subList є живим представленням.");
    }
}
