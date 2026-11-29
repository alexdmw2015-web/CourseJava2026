import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        CashMachine machine = new CashMachine();
        int sum = in.nextInt();
        System.out.println(machine.checkCash(sum));
    }
}
