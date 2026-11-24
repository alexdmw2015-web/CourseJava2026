package ru.course.lesson02;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringTokenizer;

public class HairBusinessBinaryMask {

    private static final Path IN_PATH  = Path.of("src/ru/course/lesson02/INPUT.txt");
    private static final Path OUT_PATH = Path.of("src/ru/course/lesson02/OUTPUT.md");

    // ======================= ТОЧКА ВХОДА =======================
    public static void main(String[] args) throws IOException {
        int source   = readSourceChoice();
        int choice   = readAlgorithmChoice();
        Input input  = readInput(source);
        RunResult r  = switch (choice) {
            case 1 -> runBinaryMask(input);
            case 2 -> runGreedy(input);
            default -> null;
        };
        if (r == null) {
            System.out.println("Неверный выбор алгоритма. Завершение.");
            return;
        }
        writeOutput(OUT_PATH, r);
        System.out.println("Результат записан в " + OUT_PATH);
    }
    // ===========================================================

    /** Выбор источника данных. */
    private static int readSourceChoice() {
        System.out.println("Откуда взять данные?");
        System.out.println("  1 - из файла " + IN_PATH);
        System.out.println("  2 - ввести в консоли");
        return parseIntSafe(IO.readln("Ваш выбор: "));
    }

    /** Выбор алгоритма. */
    private static int readAlgorithmChoice() {
        System.out.println("Выберите алгоритм:");
        System.out.println("  1 - битовые маски");
        System.out.println("  2 - жадный алгоритм");
        return parseIntSafe(IO.readln("Ваш выбор: "));
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Чтение данных из выбранного источника. */
    private static Input readInput(int source) throws IOException {
        return (source == 1) ? readInputFromFile(IN_PATH) : readInputFromConsole();
    }

    private static Input readInputFromFile(Path path) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            int n = Integer.parseInt(br.readLine().trim());
            int[] c = new int[n];
            StringTokenizer st = new StringTokenizer(br.readLine());
            for (int i = 0; i < n; i++) {
                c[i] = Integer.parseInt(st.nextToken());
            }
            return new Input(n, c);
        }
    }

    private static Input readInputFromConsole() {
        int n = Integer.parseInt(IO.readln("Введите количество дней: ").trim());
        int[] c = new int[n];
        for (int i = 0; i < n; i++) {
            c[i] = Integer.parseInt(IO.readln("День " + (i+1) + ": ").trim());
        }
        return new Input(n, c);
    }

    // ================== АЛГОРИТМ 1: БИТОВЫЕ МАСКИ ==================
    private static RunResult runBinaryMask(Input input) {
        int n = input.n;
        int[] c = input.c;

        List<Combo> combos = new ArrayList<>();
        long bestMoney = -1;

        for (int mask = 0; mask < (1 << n); mask++) {
            if ((mask & (1 << (n - 1))) == 0) continue;

            long money = 0;
            long length = 1;
            long[] daily = new long[n];
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    long sale = length * c[i];
                    money += sale;
                    daily[i] = sale;
                    length = 0;
                }
                length++;
            }

            String bits = Integer.toBinaryString(mask);
            String reversed = new StringBuilder(bits).reverse().toString();
            combos.add(new Combo(reversed, money, daily));

            if (money > bestMoney) bestMoney = money;
        }

        combos.sort(Comparator.comparingLong((Combo cb) -> cb.sum).reversed());
        return new RunResult("битовые маски", n, c, bestMoney, combos);
    }

    // ================== АЛГОРИТМ 2: ЖАДНЫЙ ==================
    private static RunResult runGreedy(Input input) {
        int n = input.n;
        int[] days = input.c;

        int max = Integer.MIN_VALUE;
        long sum = 0;
        boolean[] sell = new boolean[n];
        for (int i = n - 1; i >= 0; i--) {
            if (days[i] > max) {
                max = days[i];
                sell[i] = true;
            }
            sum += max;
        }

        // Формируем одну «псевдокомбинацию» в том же формате, что и для масок
        long[] daily = new long[n];
        long length = 1;
        for (int i = 0; i < n; i++) {
            if (sell[i]) {
                daily[i] = length * days[i];
                length = 0;
            }
            length++;
        }
        StringBuilder bits = new StringBuilder();
        for (int i = 0; i < n; i++) bits.append(sell[i] ? '1' : '0');

        List<Combo> combos = List.of(new Combo(bits.toString(), sum, daily));
        return new RunResult("жадный", n, days, sum, combos);
    }

    // ===================== ОБЩИЙ ВЫВОД =====================
    private static void writeOutput(Path path, RunResult r) throws IOException {
        // в консоль — краткий итог
        System.out.println("Алгоритм: " + r.algorithm);
        System.out.println("Максимальная сумма: " + r.bestSum);

        // в файл — MD-таблица
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(path, StandardCharsets.UTF_8))) {
            pw.println("# Результат: " + r.algorithm);
            pw.println();
            pw.println("Максимальная сумма: **" + r.bestSum + "**");
            pw.println();
            if ("битовые маски".equals(r.algorithm)) {
                pw.println("1 = продавать, 0 = держать");
                pw.println();
            } else {
                pw.println("_Показана одна траектория жадного алгоритма._");
                pw.println();
            }
            writeTableHeader(pw, r.n);
            writeTableRows(pw, r);
        }
    }

    private static void writeTableHeader(PrintWriter pw, int n) {
        StringBuilder header = new StringBuilder("| # | Комбинация | Сумма |");
        StringBuilder sep    = new StringBuilder("|---|------------|-------|");
        for (int i = 0; i < n; i++) {
            header.append(" День ").append(i+1).append(" |");
            sep.append("------|");
        }
        pw.println(header);
        pw.println(sep);
    }

    private static void writeTableRows(PrintWriter pw, RunResult r) {
        int idx = 1;
        for (Combo cb : r.combos) {
            String sumCell = (cb.sum == r.bestSum)
                    ? cb.sum + " ⭐"
                    : String.valueOf(cb.sum);

            StringBuilder row = new StringBuilder();
            row.append("| ").append(idx)
                    .append(" | `").append(cb.bits).append("`")
                    .append(" | ").append(sumCell).append(" |");
            for (long v : cb.daily) row.append(" ").append(v).append(" |");
            pw.println(row);
            idx++;
        }
    }

    // ===================== МОДЕЛИ =====================
    static class Combo {
        String bits;
        long sum;
        long[] daily;

        Combo(String bits, long sum, long[] daily) {
            this.bits = bits;
            this.sum = sum;
            this.daily = daily;
        }
    }

    static class Input {
        int n;
        int[] c;

        Input(int n, int[] c) {
            this.n = n;
            this.c = c;
        }
    }

    static class RunResult {
        String algorithm;
        int n;
        int[] c;
        long bestSum;
        List<Combo> combos;

        RunResult(String algorithm, int n, int[] c, long bestSum, List<Combo> combos) {
            this.algorithm = algorithm;
            this.n = n;
            this.c = c;
            this.bestSum = bestSum;
            this.combos = combos;
        }
    }
}