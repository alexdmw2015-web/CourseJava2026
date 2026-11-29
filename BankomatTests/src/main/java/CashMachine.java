public class CashMachine {

    public String checkCash(int sumNeeded) {
        if (sumNeeded < 0 || sumNeeded % 100 != 0) {
            return "Сумма должна быть неотрицательной и кратной 100";
        }

        int remaining = sumNeeded;
        int[] given = new int[Banknote.values().length];

        for (Banknote b : Banknote.values()) {
            given[b.ordinal()] = Math.min(remaining / b.nominal, b.count);
            remaining -= given[b.ordinal()] * b.nominal;
        }

        if (remaining != 0) {
            return "Невозможно выдать сумму " + sumNeeded;
        }

        StringBuilder sb = new StringBuilder();
        for (Banknote b : Banknote.values()) {
            if (given[b.ordinal()] > 0) {
                sb.append(b)
                        .append(" (").append(b.nominal).append(" руб.): ")
                        .append(given[b.ordinal()]).append(" шт.\n");
            }
        }
        return sb.length() > 0 ? sb.toString() : "Сумма 0 — купюры не нужны";
    }
}
