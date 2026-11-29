import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CashMachineTest {
    private final CashMachine machine = new CashMachine();

    @Test
    void test5500() {
        String expected = "FIVE_THOUSAND (5000 руб.): 1 шт.\n"
                + "FIVE_HUNDRED (500 руб.): 1 шт.\n";
        assertEquals(expected, machine.checkCash(5500));
    }

    @Test
    void testImpossibleSum() {
        assertEquals("Невозможно выдать сумму 60000", machine.checkCash(60000));
    }

    @Test
    void testNotMultipleOf100() {
        assertEquals("Сумма должна быть неотрицательной и кратной 100",
                machine.checkCash(5555));
    }

    @Test
    void testNegativeSum() {
        assertEquals("Сумма должна быть неотрицательной и кратной 100",
                machine.checkCash(-1));
    }

}
