package org.example;

public class Arac {
    public String seferNo = "*";
    public int aracNo;
    public String plaka;
    public double giseSaati;
    public int tip; // 1: Ağır Vasıta, 2: Otomobil

    public Arac(String plaka, double saat, int tip) {
        this.plaka = plaka;
        this.giseSaati = saat;
        this.tip = tip;
    }
}
