package ru.course.lesson03;

public class Operations {
    static void main() {
//        exemple1();
        exemple2();
    }

    private static void exemple1() {
        double x = 25, y = 16, z = 15;
        x =42; // присваиваине
        y -=1; // присваивание с вычитанием
        z *=10; // присваивание с умноженим
        IO.println(x +" "+y +" "+z);
    }

    private static void exemple2() {
        double x = 25, y = 16, z = 15;
        double a = x + y/z;
        IO.println(a);
        double b = (x + y)/z;
        IO.println(b);
    }
}
