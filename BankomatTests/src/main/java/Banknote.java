public enum Banknote {
    FIVE_THOUSAND(5000, 5),   // (номинал, сколько есть)
    THOUSAND(1000, 10),
    FIVE_HUNDRED(500, 20),
    HUNDRED(100, 50);

    final int nominal;
    int count;

    Banknote(int nominal, int count) {
        this.nominal = nominal;
        this.count = count;
    }
}