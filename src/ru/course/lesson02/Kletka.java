package ru.course.lesson02;

public class Kletka {
    public static void main(String[] args) {
        // Создаём два объекта клеток разного цвета
        Cell cell1 = new Cell(4, 1, "pink");
        Cell cell2 = new Cell(2, 5, "blue");

        // Все реализации через один интерфейс — полиморфизм в действии
        GetDistance[] calculators = {
                new EuclideanCenterDistance(),   // между центрами (Евклидово)
                new EuclideanCornerDistance(),   // между углами (Евклидово)
                new ManhattanDistance(),         // по Нейману (манхэттенское)
                new MooreDistance()              // по Муру (Чебышёв)
        };

        for (GetDistance calc : calculators) {
            double d = calc.calculate(cell1, cell2);
            System.out.println(calc.getName() + ": " + d);
        }
    }
}

class Cell {
    int x;
    int y;
    String color;

    public Cell(int x, int y, String color) {
        this.x = x;
        this.y = y;
        this.color = color;
    }
}

interface GetDistance {
    double calculate(Cell a, Cell b);

    // Название способа
    String getName();
}

/** Евклидово расстояние между центрами клеток */
class EuclideanCenterDistance implements GetDistance {
    @Override
    public double calculate(Cell a, Cell b) {
        int dx = a.x - b.x;
        int dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String getName() {
        return "Евклидово (центры)";
    }
}

/** Евклидово расстояние между ближайшими углами клеток */
class EuclideanCornerDistance implements GetDistance {
    @Override
    public double calculate(Cell a, Cell b) {
        // Клетка занимает квадрат 1×1: от центра до угла — 0.5 в каждую сторону.
        // Ближайшие углы: расстояние по каждой оси уменьшается на 1 (0.5 + 0.5).
        int dx = Math.max(Math.abs(a.x - b.x) - 1, 0);
        int dy = Math.max(Math.abs(a.y - b.y) - 1, 0);
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String getName() {
        return "Евклидово (углы)";
    }
}

/** Манхэттенское расстояние только по горизонтали и вертикали */
class ManhattanDistance implements GetDistance {
    @Override
    public double calculate(Cell a, Cell b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    @Override
    public String getName() {
        return "Манхэттенское (фон Нейман)";
    }
}

/** Расстояние по Муру (ходы короля — максимум из двух осей, метрика Чебышёва) */
class MooreDistance implements GetDistance {
    @Override
    public double calculate(Cell a, Cell b) {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
    }

    @Override
    public String getName() {
        return "По Муру (Чебышёв)";
    }
}
