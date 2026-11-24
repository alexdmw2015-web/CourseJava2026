import java.util.Scanner;

public class Calculator {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Введите первое число: ");
            int a = scanner.nextInt();

            System.out.print("Введите второе число: ");
            int b = scanner.nextInt();

            System.out.println("Выберите операцию:");
            System.out.println("1 — сложение (+)");
            System.out.println("2 — вычитание (-)");
            System.out.println("3 — умножение (*)");
            System.out.println("4 — деление (/)");
            System.out.print("Ваш выбор: ");
            int choice = scanner.nextInt();

            MyCalculator calc = null;
            String symbol = "";

            switch (choice) {
                case 1: calc = new Sum(); symbol = "+"; break;
                case 2: calc = new Sub(); symbol = "-"; break;
                case 3: calc = new Mul(); symbol = "*"; break;
                case 4: calc = new Div(); symbol = "/"; break;
                default:
                    System.out.println("Неизвестная операция: " + choice);
                    return;
            }

            int result = calc.calculate(a, b);
            System.out.println(a + " " + symbol + " " + b + " = " + result);
        }
    }

    interface MyCalculator {
        int calculate(int a, int b);
    }

    static class Sum implements MyCalculator {
        @Override
        public int calculate(int a, int b) {
            return a + b;
        }
    }

    static class Sub implements MyCalculator {
        @Override
        public int calculate(int a, int b) {
            return a - b;
        }
    }

    static class Mul implements MyCalculator {
        @Override
        public int calculate(int a, int b) {
            return a * b;
        }
    }

    static class Div implements MyCalculator {
        @Override
        public int calculate(int a, int b) {
            if (b == 0) {
                System.out.println("Ошибка: деление на 0");
                return 0;
            }
            return a / b;          // целочисленное деление (5 / 2 == 2)
        }
    }
}
