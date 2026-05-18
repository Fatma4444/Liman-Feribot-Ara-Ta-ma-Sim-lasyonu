package org.example;

public class Feribot {
    public String seferNo;
    public int fNo;
    public double rGirisSaati;
    public double rKalkis;
    public double gercekKalkis;
    public Stack<Arac> alt = new Stack<>(5); // Giriş katı: Ağır vasıtalar
    public Stack<Arac> ust = new Stack<>(5); // Üst kat: Otomobiller

    public Feribot(String sNo, int fNo, double giris, double kalkis) {
        this.seferNo = sNo;
        this.fNo = fNo;
        this.rGirisSaati = giris;
        this.rKalkis = kalkis;
    }

    /**
     * Kalkış şartları:
     * 1) Her iki kat %100 dolu → saat beklenmez, hemen kalkış
     * 2) Kalkış saati geldi VE her iki kat >= %50 (>=3 araç) dolu → kalkış
     * 3) Kalkış saati geldi VE herhangi bir kat %100 (5 araç) dolu → kalkış
     *
     * NOT: gercekKalkis her zaman feribota SON BİNEN aracın gişe saatidir.
     * (Proje tanımı: "feribotun kalkış şartını sağlayan aracın gişe giriş saati
     *  feribotun kalkış saati olarak kabul edilir")
     * Gecikme = max(0, gercekKalkis - rKalkis)
     */
    public boolean kalkisSartiSaglandiMi(double anlikZaman) {
        int a = alt.size();
        int u = ust.size();

        // Kural 1: Her iki kat tam dolu (erken kalkış, saat beklenmez)
        if (a == 5 && u == 5) return true;

        // Kalkış saati geldiyse diğer kuralları kontrol et
        if (anlikZaman >= rKalkis) {
            // Kural 2: Her iki kat en az %50 (>=3 araç)
            if (a >= 3 && u >= 3) return true;
            // Kural 3: Herhangi bir kat %100 dolu
            if (a == 5 || u == 5) return true;
        }

        return false;
    }
}