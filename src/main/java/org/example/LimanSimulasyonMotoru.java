package org.example;

import java.io.*;
import java.util.*;

public class LimanSimulasyonMotoru {

    private HashTable ht;
    private List<Arac> tumAraclar;
    private java.util.function.Consumer<String> logYazici;

    public LimanSimulasyonMotoru(java.util.function.Consumer<String> logYazici) {
        this.logYazici = logYazici;
        this.ht = new HashTable();
        this.tumAraclar = new ArrayList<>();
    }

    public HashTable getHashTable() {
        return ht;
    }

    public List<Arac> getTumAraclar() {
        return tumAraclar;
    }

    public void temizle() {
        tumAraclar.clear();
        ht = new HashTable();
    }

    public void aracEkle(String plaka, double saat, int tip) {
        if (ht.plakaVarMi(plaka)) {
            goster(">>> UYARI: " + plaka + " plakalı araç sistemde ZATEN KAYITLI. Tekrar eklenemez.\n");
            return;
        }

        ht.ekle(plaka);
        tumAraclar.add(new Arac(plaka, saat, tip));

        try (FileWriter fw = new FileWriter("Arac.txt", true);
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.newLine();
            bw.write("*-*-" + plaka + "-" + String.format("%.2f", saat) + "-" + tip);

        } catch (IOException ex) {
            goster("HATA: Arac.txt dosyasına yazılamadı: " + ex.getMessage() + "\n");
            return;
        }

        goster(">>> " + plaka + " plakalı araç sisteme EKLENDİ ve Arac.txt güncellendi.\n");
    }

    public void calistir() {
        try {
            temizle();

            Queue<Feribot> feribotKuyrugu = new Queue<>();

            Scanner sA = new Scanner(new File("Arac.txt"));

            while (sA.hasNextLine()) {
                String line = sA.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("-");
                if (p.length < 5) continue;

                String plaka = p[2];
                double giseSaati = Double.parseDouble(p[3]);
                int tip = Integer.parseInt(p[4]);

                if (!ht.plakaVarMi(plaka)) {
                    ht.ekle(plaka);
                    tumAraclar.add(new Arac(plaka, giseSaati, tip));
                }
            }

            tumAraclar.sort(Comparator.comparingDouble(a -> a.giseSaati));

            for (int i = 0; i < tumAraclar.size(); i++) {
                tumAraclar.get(i).aracNo = i + 1;
            }

            Scanner sF = new Scanner(new File("Feribot.txt"));

            while (sF.hasNextLine()) {
                String line = sF.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("-");
                if (p.length < 4) continue;

                Feribot f = new Feribot(
                        p[0],
                        Integer.parseInt(p[1]),
                        Double.parseDouble(p[2]),
                        Double.parseDouble(p[3])
                );

                feribotKuyrugu.enqueue(f);
            }

            double suankiZaman = 0;
            int aracIdx = 0;

            Queue<Arac> bekleyen1 = new Queue<>();
            Queue<Arac> bekleyen2 = new Queue<>();

            goster("========== SİMÜLASYON BAŞLADI ==========\n\n");

            while (!feribotKuyrugu.isEmpty()) {
                Feribot f = feribotKuyrugu.dequeue();

                suankiZaman = Math.max(suankiZaman, f.rGirisSaati);

                double sonBinenGiseSaati = 0;
                boolean gemiRihtimda = true;

                while (gemiRihtimda) {

                    while (aracIdx < tumAraclar.size()
                            && tumAraclar.get(aracIdx).giseSaati <= suankiZaman) {

                        Arac a = tumAraclar.get(aracIdx++);

                        if (a.aracNo % 2 != 0) {
                            bekleyen1.enqueue(a);
                        } else {
                            bekleyen2.enqueue(a);
                        }
                    }

                    boolean yuklemeOldu = false;

                    if (!bekleyen1.isEmpty() && yukleDene(f, bekleyen1.peek())) {
                        Arac yuklenen = bekleyen1.dequeue();
                        yuklenen.seferNo = f.seferNo;
                        sonBinenGiseSaati = yuklenen.giseSaati;
                        yuklemeOldu = true;
                    }

                    if (!bekleyen2.isEmpty() && yukleDene(f, bekleyen2.peek())) {
                        Arac yuklenen = bekleyen2.dequeue();
                        yuklenen.seferNo = f.seferNo;
                        sonBinenGiseSaati = Math.max(sonBinenGiseSaati, yuklenen.giseSaati);
                        yuklemeOldu = true;
                    }

                    boolean erkenKalkis = (f.alt.size() == 5 && f.ust.size() == 5);
                    boolean saatGeldi = (suankiZaman >= f.rKalkis);
                    boolean kural1 = saatGeldi && (f.alt.size() >= 3 && f.ust.size() >= 3);
                    boolean kural2 = saatGeldi && (f.alt.size() == 5 || f.ust.size() == 5);

                    if (erkenKalkis || kural1 || kural2) {

                        if (erkenKalkis) {
                            f.gercekKalkis = sonBinenGiseSaati;
                        } else {
                            f.gercekKalkis = Math.max(sonBinenGiseSaati, f.rKalkis);
                        }

                        raporla(f);
                        suankiZaman = Math.max(suankiZaman, f.gercekKalkis);
                        gemiRihtimda = false;

                    } else if (!yuklemeOldu) {

                        if (aracIdx < tumAraclar.size()) {
                            double sonrakiAracSaati = tumAraclar.get(aracIdx).giseSaati;

                            if (suankiZaman < f.rKalkis) {
                                suankiZaman = Math.min(sonrakiAracSaati, f.rKalkis);
                            } else {
                                suankiZaman = sonrakiAracSaati;
                            }

                        } else {

                            if (suankiZaman < f.rKalkis) {
                                suankiZaman = f.rKalkis;
                            } else {
                                f.gercekKalkis = sonBinenGiseSaati;
                                raporla(f);
                                suankiZaman = Math.max(suankiZaman, f.gercekKalkis);
                                gemiRihtimda = false;
                            }
                        }
                    }
                }
            }

        } catch (Exception ex) {
            goster("Hata: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    private boolean yukleDene(Feribot f, Arac a) {
        if (a.tip == 1 && f.alt.size() < 5) {
            f.alt.push(a);
            return true;
        }

        if (a.tip == 2 && f.ust.size() < 5) {
            f.ust.push(a);
            return true;
        }

        return false;
    }

    private void raporla(Feribot f) {
        double gecikme = Math.max(0, f.gercekKalkis - f.rKalkis);

        goster(String.format("Sefer No = %s%n", f.seferNo));
        goster(String.format("Feribot No = %d%n", f.fNo));
        goster(String.format("Kalkış Saati = %05.2f%n", f.rKalkis));
        goster(String.format("Gerçekleşen Kalkış Saati = %05.2f%n", f.gercekKalkis));
        goster(String.format("Gecikme Süresi = %05.2f%n%n", gecikme));

        goster("Giriş Kat Araç Bilgileri\n");

        List<Arac> altListe = stackToList(f.alt);

        if (altListe.isEmpty()) {
            goster("....\n\n");
        } else {
            for (int i = 0; i < altListe.size(); i++) {
                goster(String.format("%d Nolu Alan = %s%n", (i + 1), altListe.get(i).plaka));
            }
            goster("....\n\n");
        }

        goster("Üst Kat Araç Bilgileri\n");

        List<Arac> ustListe = stackToList(f.ust);

        if (ustListe.isEmpty()) {
            goster("....\n\n");
        } else {
            for (int i = 0; i < ustListe.size(); i++) {
                goster(String.format("%d Nolu Alan = %s%n", (i + 1), ustListe.get(i).plaka));
            }
            goster("....\n\n");
        }

        goster("--------------------------------------------------\n\n");
    }

    private List<Arac> stackToList(Stack<Arac> s) {
        List<Arac> list = new ArrayList<>();
        Stack<Arac> gecici = new Stack<>(100);

        while (!s.isEmpty()) {
            Arac a = s.pop();
            list.add(a);
            gecici.push(a);
        }

        while (!gecici.isEmpty()) {
            s.push(gecici.pop());
        }

        Collections.reverse(list);
        return list;
    }

    private void goster(String mesaj) {
        if (logYazici != null) {
            logYazici.accept(mesaj);
        }
    }
}