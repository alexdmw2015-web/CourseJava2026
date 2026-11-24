package ru.course.lesson02;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

// https://acmp.ru/index.asp?main=task&id_task=124

public class Task10TrafficLights {
    public static void main(String[] args) {
        int crossRoadNumber = Integer.parseInt(IO.readln("Введите количество перекрестков: "));

        int tunnels = Integer.parseInt(IO.readln("Введите количество тоннелей: "));

        int[] crossRoads = new int[tunnels * 2];
        IO.println("Введите номера перекрестков в каждом тоннеле: ");

        int[] count = new int[crossRoadNumber + 1];   // индексы 1…N

        for (int i = 0; i < tunnels; i++) {
            String[] p = IO.readln().split("\\s+");
            int a = Integer.parseInt(p[0]);
            int b = Integer.parseInt(p[1]);
            count[a]++;
            count[b]++;
        }

        for (int i = 1; i <= crossRoadNumber; i++) IO.println(count[i]);

    }
}